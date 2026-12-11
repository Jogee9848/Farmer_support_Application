import React, { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import api from '../services/api';

export default function Forum({ farmerId }) {
  const { t } = useTranslation();
  const [posts, setPosts] = useState([]);
  const [title, setTitle] = useState('');
  const [content, setContent] = useState('');
  const [showForm, setShowForm] = useState(false);

  const loadPosts = () => api.get('/forum/posts').then((res) => setPosts(res.data.data));
  useEffect(() => { loadPosts(); }, []);

  const submitPost = async (e) => {
    e.preventDefault();
    await api.post('/forum/posts', { farmerId, title, content, category: 'General' });
    setTitle(''); setContent(''); setShowForm(false);
    loadPosts();
  };

  return (
    <div className="card">
      <h3>💬 {t('forum.title')}</h3>
      <button className="btn-secondary" onClick={() => setShowForm(!showForm)}>+ {t('forum.newPost')}</button>
      {showForm && (
        <form onSubmit={submitPost} style={{ marginTop: 12 }}>
          <div className="form-group">
            <label>{t('forum.postTitle')}</label>
            <input value={title} onChange={(e) => setTitle(e.target.value)} required />
          </div>
          <div className="form-group">
            <label>{t('forum.postContent')}</label>
            <textarea rows={3} value={content} onChange={(e) => setContent(e.target.value)} required />
          </div>
          <button className="btn-primary">{t('common.submit')}</button>
        </form>
      )}
      <div style={{ marginTop: 16 }}>
        {posts.map((p) => (
          <div key={p.post_id} style={{ borderBottom: '1px solid #eee', padding: '10px 0' }}>
            <strong>{p.title}</strong>
            <p style={{ margin: '4px 0', fontSize: '0.9rem' }}>{p.content}</p>
            <small style={{ color: '#888' }}>by {p.full_name}</small>
          </div>
        ))}
      </div>
    </div>
  );
}
