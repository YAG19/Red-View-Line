-- Create reviews table
CREATE TABLE reviews (
    id VARCHAR(36) PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL,
    product_id VARCHAR(36) NOT NULL,
    content TEXT NOT NULL,
    rating INTEGER NOT NULL CHECK (rating >= 1 AND rating <= 5),
    review_date TIMESTAMP NOT NULL,
    source VARCHAR(20) NOT NULL CHECK (source IN ('NATIVE', 'REDDIT')),
    external_id VARCHAR(255),
    external_url VARCHAR(500),
    sentiment_data JSONB,
    is_verified BOOLEAN NOT NULL DEFAULT false,
    is_flagged BOOLEAN NOT NULL DEFAULT false,
    flag_reason VARCHAR(500),
    helpful_count INTEGER NOT NULL DEFAULT 0,
    unhelpful_count INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT DEFAULT 0
);

-- Create review_timelines table
CREATE TABLE review_timelines (
    id VARCHAR(36) PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL,
    product_id VARCHAR(36) NOT NULL,
    timeline_data JSONB,
    last_updated TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    review_count INTEGER NOT NULL DEFAULT 0,
    first_review_date TIMESTAMP,
    latest_review_date TIMESTAMP,
    average_rating DECIMAL(3,2),
    sentiment_trend VARCHAR(20),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT DEFAULT 0
);

-- Create indexes for reviews table
CREATE INDEX idx_review_user_id ON reviews(user_id);
CREATE INDEX idx_review_product_id ON reviews(product_id);
CREATE INDEX idx_review_date ON reviews(review_date);
CREATE INDEX idx_review_source ON reviews(source);
CREATE INDEX idx_review_rating ON reviews(rating);

-- Create indexes for review_timelines table
CREATE INDEX idx_timeline_user_id ON review_timelines(user_id);
CREATE INDEX idx_timeline_product_id ON review_timelines(product_id);
CREATE UNIQUE INDEX idx_timeline_user_product ON review_timelines(user_id, product_id);
CREATE INDEX idx_timeline_last_updated ON review_timelines(last_updated);

-- Create updated_at trigger function if it doesn't exist
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Create triggers for updated_at columns
CREATE TRIGGER update_reviews_updated_at 
    BEFORE UPDATE ON reviews 
    FOR EACH ROW 
    EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_review_timelines_updated_at 
    BEFORE UPDATE ON review_timelines 
    FOR EACH ROW 
    EXECUTE FUNCTION update_updated_at_column();