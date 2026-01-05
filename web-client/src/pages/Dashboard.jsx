import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import axios from 'axios';
import { 
  LayoutDashboard, User, LogOut, Settings, Loader2, Award, 
  Users, MessageSquare, BarChart2, TrendingUp, PieChart, 
  ArrowUpRight, Clock, ThumbsUp, MessageCircle
} from 'lucide-react';

const Dashboard = () => {
  const navigate = useNavigate();
  const [loading, setLoading] = useState(true);
  const [profile, setProfile] = useState(null);
  const [subreddits, setSubreddits] = useState([]);
  const [posts, setPosts] = useState([]);

  useEffect(() => {
    fetchData();
  }, []);

  const fetchData = async () => {
    try {
      const token = localStorage.getItem('auth_token');
      if (!token) {
        navigate('/login');
        return;
      }

      const baseUrl = import.meta.env.VITE_API_BASE_URL || '';
      
      // Fetch user profile
      const profileRes = await axios.get(`${baseUrl}/auth/reddit/me`);
      setProfile(profileRes.data);

      // Fetch subreddits
      const subsRes = await axios.get(`${baseUrl}/auth/reddit/subreddits`);
      if (subsRes.data && subsRes.data.data && subsRes.data.data.children) {
        setSubreddits(subsRes.data.data.children.slice(0, 5));
      }

      // Fetch posts
      const postsRes = await axios.get(`${baseUrl}/auth/reddit/posts`);
      if (postsRes.data && postsRes.data.data && postsRes.data.data.children) {
        setPosts(postsRes.data.data.children);
      }

      setLoading(false);
    } catch (error) {
      console.error('Error fetching dashboard data:', error);
      setLoading(false);
    }
  };

  const handleLogout = () => {
    localStorage.removeItem('auth_token');
    navigate('/login');
  };

  if (loading) {
    return (
      <div style={{ height: '100vh', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
        <Loader2 className="animate-spin" size={48} style={{ color: '#ff4500' }} />
      </div>
    );
  }

  // Calculate some basic mock analytics
  const totalUpvotes = posts.reduce((sum, post) => sum + post.data.ups, 0);
  const avgComments = posts.length > 0 ? (posts.reduce((sum, post) => sum + post.data.num_comments, 0) / posts.length).toFixed(1) : 0;

  return (
    <div style={{ display: 'flex', minHeight: '100vh' }}>
      {/* Sidebar */}
      <aside className="glass" style={{ width: '260px', borderRadius: '0', borderLeft: 'none', borderTop: 'none', borderBottom: 'none', padding: '1.5rem', display: 'flex', flexDirection: 'column', position: 'fixed', height: '100vh' }}>
        <div style={{ fontWeight: 'bold', fontSize: '1.25rem', marginBottom: '2.5rem', display: 'flex', alignItems: 'center', gap: '10px' }}>
          <div style={{ backgroundColor: '#ff4500', padding: '8px', borderRadius: '12px', color: 'white' }}>
            <TrendingUp size={20} />
          </div>
          RedView
        </div>

        <nav style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem', flex: 1 }}>
          <div style={{ padding: '12px 15px', borderRadius: '12px', backgroundColor: 'rgba(255, 69, 0, 0.1)', color: '#ff4500', display: 'flex', alignItems: 'center', gap: '12px', fontWeight: '600' }}>
            <LayoutDashboard size={18} /> Dashboard
          </div>
          <div style={{ padding: '12px 15px', borderRadius: '12px', display: 'flex', alignItems: 'center', gap: '12px', color: 'var(--text-secondary)', cursor: 'pointer' }}>
            <PieChart size={18} /> Analytics
          </div>
          <div style={{ padding: '12px 15px', borderRadius: '12px', display: 'flex', alignItems: 'center', gap: '12px', color: 'var(--text-secondary)', cursor: 'pointer' }}>
            <User size={18} /> Profile
          </div>
          <div style={{ padding: '12px 15px', borderRadius: '12px', display: 'flex', alignItems: 'center', gap: '12px', color: 'var(--text-secondary)', cursor: 'pointer' }}>
            <Settings size={18} /> Settings
          </div>
        </nav>

        <button onClick={handleLogout} style={{ background: 'rgba(255, 255, 255, 0.05)', color: 'var(--text-secondary)', display: 'flex', alignItems: 'center', gap: '12px', padding: '12px 15px', border: '1px solid var(--border-color)', borderRadius: '12px', cursor: 'pointer', transition: 'var(--transition)' }}>
          <LogOut size={18} /> Logout
        </button>
      </aside>

      {/* Main Content */}
      <main style={{ flex: 1, padding: '3rem', marginLeft: '260px', maxWidth: '1200px' }}>
        <header style={{ marginBottom: '3rem', display: 'flex', justifyContent: 'space-between', alignItems: 'flex-end' }}>
          <div>
            <p style={{ color: 'var(--accent-color)', fontWeight: '600', textTransform: 'uppercase', fontSize: '0.8rem', letterSpacing: '1px' }}>Overview</p>
            <h1 style={{ fontSize: '2.5rem', marginTop: '0.5rem' }}>Welcome back, {profile?.username}</h1>
          </div>
          <div style={{ display: 'flex', alignItems: 'center', gap: '15px', backgroundColor: 'var(--glass-bg)', padding: '10px 20px', borderRadius: '15px', border: '1px solid var(--border-color)' }}>
             <Clock size={16} style={{ color: 'var(--text-secondary)' }} />
             <span style={{ fontSize: '0.9rem' }}>Last synced: Just now</span>
          </div>
        </header>

        {/* Stats Grid */}
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: '1.5rem', marginBottom: '3rem' }}>
          <div className="glass" style={{ padding: '1.5rem' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '1rem' }}>
              <div style={{ backgroundColor: 'rgba(255, 69, 0, 0.1)', padding: '10px', borderRadius: '10px' }}><Award size={20} style={{ color: '#ff4500' }} /></div>
              <ArrowUpRight size={16} style={{ color: '#4caf50' }} />
            </div>
            <p style={{ fontSize: '0.85rem', color: 'var(--text-secondary)', marginBottom: '4px' }}>Total Karma</p>
            <p style={{ fontSize: '1.75rem', fontWeight: 'bold' }}>{profile?.totalKarma?.toLocaleString()}</p>
          </div>
          
          <div className="glass" style={{ padding: '1.5rem' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '1rem' }}>
              <div style={{ backgroundColor: 'rgba(76, 175, 80, 0.1)', padding: '10px', borderRadius: '10px' }}><ThumbsUp size={20} style={{ color: '#4caf50' }} /></div>
              <ArrowUpRight size={16} style={{ color: '#4caf50' }} />
            </div>
            <p style={{ fontSize: '0.85rem', color: 'var(--text-secondary)', marginBottom: '4px' }}>Recent Upvotes</p>
            <p style={{ fontSize: '1.75rem', fontWeight: 'bold' }}>{totalUpvotes.toLocaleString()}</p>
          </div>

          <div className="glass" style={{ padding: '1.5rem' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '1rem' }}>
              <div style={{ backgroundColor: 'rgba(33, 150, 243, 0.1)', padding: '10px', borderRadius: '10px' }}><MessageCircle size={20} style={{ color: '#2196f3' }} /></div>
              <span style={{ color: 'var(--text-secondary)', fontSize: '0.75rem' }}>AVG</span>
            </div>
            <p style={{ fontSize: '0.85rem', color: 'var(--text-secondary)', marginBottom: '4px' }}>Comments / Post</p>
            <p style={{ fontSize: '1.75rem', fontWeight: 'bold' }}>{avgComments}</p>
          </div>

          <div className="glass" style={{ padding: '1.5rem' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '1rem' }}>
              <div style={{ backgroundColor: 'rgba(156, 39, 176, 0.1)', padding: '10px', borderRadius: '10px' }}><Users size={20} style={{ color: '#9c27b0' }} /></div>
            </div>
            <p style={{ fontSize: '0.85rem', color: 'var(--text-secondary)', marginBottom: '4px' }}>Communities</p>
            <p style={{ fontSize: '1.75rem', fontWeight: 'bold' }}>{subreddits.length}</p>
          </div>
        </div>

        <div style={{ display: 'grid', gridTemplateColumns: '1.8fr 1fr', gap: '2rem' }}>
          {/* Recent Posts Analysis */}
          <div className="glass" style={{ padding: '2rem' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '2rem' }}>
              <h3 style={{ fontSize: '1.25rem', display: 'flex', alignItems: 'center', gap: '10px' }}>
                <BarChart2 size={20} style={{ color: 'var(--accent-color)' }} />
                Post Performance Analysis
              </h3>
              <button style={{ fontSize: '0.85rem', color: 'var(--accent-color)', background: 'transparent', border: 'none', fontWeight: '600' }}>View All</button>
            </div>

            <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
              {posts.length > 0 ? posts.map((post, i) => (
                <div key={i} className="post-item" style={{ padding: '1.5rem', backgroundColor: 'rgba(255, 255, 255, 0.02)', borderRadius: '15px', border: '1px solid var(--border-color)', transition: 'var(--transition)', cursor: 'pointer' }}>
                  <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '1rem' }}>
                    <span style={{ fontSize: '0.75rem', fontWeight: '600', color: 'var(--accent-color)', backgroundColor: 'rgba(255, 69, 0, 0.1)', padding: '4px 10px', borderRadius: '20px' }}>
                      r/{post.data.subreddit}
                    </span>
                    <span style={{ fontSize: '0.75rem', color: 'var(--text-secondary)' }}>
                      {new Date(post.data.created_utc * 1000).toLocaleDateString()}
                    </span>
                  </div>
                  <h4 style={{ fontSize: '1.1rem', marginBottom: '1.25rem', lineHeight: '1.4' }}>{post.data.title}</h4>
                  
                  <div style={{ display: 'flex', gap: '2rem' }}>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '8px', color: 'var(--text-secondary)', fontSize: '0.85rem' }}>
                      <ThumbsUp size={16} /> {post.data.ups.toLocaleString()}
                    </div>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '8px', color: 'var(--text-secondary)', fontSize: '0.85rem' }}>
                      <MessageCircle size={16} /> {post.data.num_comments}
                    </div>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '8px', marginLeft: 'auto' }}>
                       <div style={{ height: '6px', width: '60px', backgroundColor: 'rgba(255, 255, 255, 0.1)', borderRadius: '3px', position: 'relative' }}>
                          <div style={{ position: 'absolute', left: 0, top: 0, height: '100%', width: `${Math.min(100, (post.data.ups / 500) * 100)}%`, backgroundColor: '#4caf50', borderRadius: '3px' }}></div>
                       </div>
                       <span style={{ fontSize: '0.7rem', color: '#4caf50', fontWeight: '600' }}>Engagement</span>
                    </div>
                  </div>
                </div>
              )) : (
                <div style={{ textAlign: 'center', padding: '3rem', color: 'var(--text-secondary)' }}>
                   <p>No posts found. Start sharing on Reddit!</p>
                </div>
              )}
            </div>
          </div>
          
          {/* Communities & Insights */}
          <div style={{ display: 'flex', flexDirection: 'column', gap: '2rem' }}>
            <div className="glass" style={{ padding: '2rem' }}>
              <h3 style={{ marginBottom: '1.5rem', fontSize: '1.1rem' }}>Top Communities</h3>
              <div style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
                {subreddits.map((sub, i) => (
                  <div key={i} style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
                    <div style={{ width: '40px', height: '40px', backgroundColor: 'rgba(255, 69, 0, 0.1)', borderRadius: '12px', display: 'flex', alignItems: 'center', justifyContent: 'center', color: '#ff4500', fontWeight: 'bold' }}>
                      r/
                    </div>
                    <div style={{ flex: 1 }}>
                      <p style={{ fontWeight: '600', fontSize: '0.95rem' }}>{sub.data.display_name_prefixed}</p>
                      <p style={{ fontSize: '0.8rem', color: 'var(--text-secondary)' }}>{sub.data.subscribers?.toLocaleString()} members</p>
                    </div>
                  </div>
                ))}
              </div>
            </div>

            <div className="glass" style={{ padding: '2rem', background: 'linear-gradient(135deg, rgba(255, 69, 0, 0.1) 0%, transparent 100%)' }}>
              <div style={{ backgroundColor: '#ff4500', width: '40px', height: '40px', borderRadius: '12px', display: 'flex', alignItems: 'center', justifyContent: 'center', marginBottom: '1.5rem', color: 'white' }}>
                 <TrendingUp size={20} />
              </div>
              <h3 style={{ marginBottom: '0.5rem', fontSize: '1.1rem' }}>Growth Suggestion</h3>
              <p style={{ color: 'var(--text-secondary)', fontSize: '0.9rem', lineHeight: '1.5', marginBottom: '1.5rem' }}>
                We've noticed high engagement on r/{posts[0]?.data.subreddit || 'your posts'}. Try posting during peak hours (10 AM EST) to maximize reach.
              </p>
              <button className="btn-primary" style={{ width: '100%', justifyContent: 'center', fontSize: '0.9rem' }}>
                Build Strategy
              </button>
            </div>
          </div>
        </div>
      </main>
    </div>
  );
};

export default Dashboard;
