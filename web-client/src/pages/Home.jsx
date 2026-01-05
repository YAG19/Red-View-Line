import React from 'react';
import { useNavigate } from 'react-router-dom';
import axios from 'axios';
import { Share2, Zap, Shield, MessageSquare } from 'lucide-react';

const Home = () => {
  const navigate = useNavigate();
  const handleRedditLogin = async () => {
    try {
      const baseUrl = import.meta.env.VITE_API_BASE_URL || '';
      const response = await axios.get(`${baseUrl}/auth/reddit/authorize`);
      const { authorizationUrl } = response.data;
      
      // Redirect to Reddit
      window.location.href = authorizationUrl;
    } catch (error) {
      console.error('Error initiating Reddit login:', error);
      alert('Failed to connect to Reddit. Make sure the auth-service is running!');
    }
  };

  return (
    <div className="home-page animate-fade-in">
      <nav className="container" style={{ padding: '2rem 0', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', fontWeight: 'bold', fontSize: '1.5rem' }}>
          <div style={{ backgroundColor: '#ff4500', padding: '6px', borderRadius: '50%' }}>
            <Share2 color="white" size={20} />
          </div>
          RedView
        </div>
        <div style={{ display: 'flex', gap: '1.5rem', alignItems: 'center' }}>
          <button onClick={() => navigate('/login')} style={{ background: 'transparent', border: 'none', color: 'white', fontWeight: '600', cursor: 'pointer' }}>Sign In</button>
          <button onClick={() => navigate('/register')} className="btn-primary" style={{ padding: '10px 20px' }}>Get Started</button>
        </div>
      </nav>

      <main className="container" style={{ textAlign: 'center', marginTop: '4rem' }}>
        <h1 style={{ fontSize: '4.5rem', fontWeight: '800', marginBottom: '1.5rem', lineHeight: '1.1' }}>
          Connect Your <span style={{ color: '#ff4500' }}>Reddit</span> <br /> 
          Experience.
        </h1>
        <p style={{ color: 'var(--text-secondary)', fontSize: '1.25rem', maxWidth: '600px', margin: '0 auto 3rem auto' }}>
          Analyze your interactions, track community sentiment, and manage your Reddit presence all in one premium interface.
        </p>

        <div style={{ display: 'flex', justifyContent: 'center', gap: '1rem', marginBottom: '6rem' }}>
          <button onClick={handleRedditLogin} className="btn-primary" style={{ padding: '16px 32px', fontSize: '1.1rem' }}>
            <MessageSquare size={20} />
            Login with Reddit
          </button>
        </div>

        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: '2rem', textAlign: 'left' }}>
          <div className="glass" style={{ padding: '2rem' }}>
            <Zap style={{ color: '#ff4500', marginBottom: '1rem' }} />
            <h3 style={{ marginBottom: '0.5rem' }}>Real-time Sync</h3>
            <p style={{ color: 'var(--text-secondary)' }}>Instantly fetch your latest posts and comments from any subreddit.</p>
          </div>
          <div className="glass" style={{ padding: '2rem' }}>
            <Shield style={{ color: '#ff4500', marginBottom: '1rem' }} />
            <h3 style={{ marginBottom: '0.5rem' }}>Secure OAuth</h3>
            <p style={{ color: 'var(--text-secondary)' }}>Your credentials never touch our servers. We use Reddit's official secure gateway.</p>
          </div>
          <div className="glass" style={{ padding: '2rem' }}>
            <Share2 style={{ color: '#ff4500', marginBottom: '1rem' }} />
            <h3 style={{ marginBottom: '0.5rem' }}>Smart Analytics</h3>
            <p style={{ color: 'var(--text-secondary)' }}>Visualise your karma trends and community impact across the platform.</p>
          </div>
        </div>
      </main>
    </div>
  );
};

export default Home;
