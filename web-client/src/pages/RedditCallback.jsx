import React, { useEffect, useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import axios from 'axios';
import { Loader2 } from 'lucide-react';

const RedditCallback = () => {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const [status, setStatus] = useState('authenticating');

  useEffect(() => {
    const code = searchParams.get('code');
    const state = searchParams.get('state');

    if (code) {
      authenticate(code, state);
    } else {
      setStatus('error');
    }
  }, [searchParams]);

  const authenticate = async (code, state) => {
    try {
      setStatus('processing');
      const baseUrl = import.meta.env.VITE_API_BASE_URL || '';
      const response = await axios.post(`${baseUrl}/auth/reddit/callback?code=${code}&state=${state}`);
      
      const { accessToken } = response.data;
      
      // Store the JWT token
      localStorage.setItem('auth_token', accessToken);
      
      setStatus('success');
      setTimeout(() => {
        navigate('/dashboard');
      }, 1500);
    } catch (error) {
      console.error('Authentication failed:', error);
      setStatus('error');
    }
  };

  return (
    <div style={{ minHeight: '100vh', display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', textAlign: 'center' }}>
      <div className="glass" style={{ padding: '3rem', maxWidth: '400px' }}>
        {status === 'processing' || status === 'authenticating' ? (
          <>
            <Loader2 className="animate-spin" size={48} style={{ color: '#ff4500', margin: '0 auto 1.5rem auto' }} />
            <h2>Connecting to Reddit</h2>
            <p style={{ color: 'var(--text-secondary)', marginTop: '1rem' }}>Verifying your credentials... This will only take a moment.</p>
          </>
        ) : status === 'success' ? (
          <>
            <div style={{ backgroundColor: '#4caf50', width: '48px', height: '48px', borderRadius: '50%', display: 'flex', alignItems: 'center', justifyContent: 'center', margin: '0 auto 1.5rem auto', color: 'white' }}>
              ✓
            </div>
            <h2>Authenticated!</h2>
            <p style={{ color: 'var(--text-secondary)', marginTop: '1rem' }}>Welcome back. Redirection you to your dashboard.</p>
          </>
        ) : (
          <>
            <div style={{ backgroundColor: '#f44336', width: '48px', height: '48px', borderRadius: '50%', display: 'flex', alignItems: 'center', justifyContent: 'center', margin: '0 auto 1.5rem auto', color: 'white' }}>
              !
            </div>
            <h2>Authentication Failed</h2>
            <p style={{ color: 'var(--text-secondary)', marginTop: '1rem' }}>We couldn't verify your Reddit account. Please try again.</p>
            <button 
              onClick={() => navigate('/')} 
              className="btn-primary" 
              style={{ margin: '1.5rem auto 0 auto' }}
            >
              Back to Home
            </button>
          </>
        )}
      </div>
    </div>
  );
};

export default RedditCallback;
