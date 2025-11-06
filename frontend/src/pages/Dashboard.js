import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { documentService } from '../services/api';
import './Dashboard.css';

const Dashboard = () => {
  const [documents, setDocuments] = useState([]);
  const [selectedFile, setSelectedFile] = useState(null);
  const [description, setDescription] = useState('');
  const [loading, setLoading] = useState(false);
  const [fetchingDocs, setFetchingDocs] = useState(true);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  useEffect(() => {
    fetchDocuments();
  }, []);

  const fetchDocuments = async () => {
    try {
      setFetchingDocs(true);
      const response = await documentService.getUserDocuments();
      setDocuments(response.data);
    } catch (err) {
      setError('Failed to fetch documents');
    } finally {
      setFetchingDocs(false);
    }
  };

  const handleFileSelect = (e) => {
    const file = e.target.files[0];
    setSelectedFile(file);
    setError('');
  };

  const handleUpload = async (e) => {
    e.preventDefault();
    
    if (!selectedFile) {
      setError('Please select a file');
      return;
    }

    setLoading(true);
    setError('');
    setSuccess('');

    try {
      await documentService.uploadDocument(selectedFile, description);
      setSuccess('✅ Document uploaded and encrypted successfully!');
      setSelectedFile(null);
      setDescription('');
      
      // Reset file input
      document.getElementById('fileInput').value = '';
      
      // Refresh documents list
      fetchDocuments();
      
      // Clear success message after 3 seconds
      setTimeout(() => setSuccess(''), 3000);
    } catch (err) {
      setError('Failed to upload document: ' + (err.response?.data || err.message));
    } finally {
      setLoading(false);
    }
  };

  const handleDownload = async (documentId, fileName) => {
    try {
      setSuccess('⏳ Downloading and decrypting...');
      
      const response = await documentService.downloadDocument(documentId);
      
      // Create blob with proper type from response
      const blob = new Blob([response.data], { 
        type: response.headers['content-type'] || 'application/octet-stream' 
      });
      
      // Create a download link
      const url = window.URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', fileName);
      link.style.display = 'none';
      document.body.appendChild(link);
      link.click();
      
      // Cleanup
      setTimeout(() => {
        document.body.removeChild(link);
        window.URL.revokeObjectURL(url);
      }, 100);
      
      setSuccess('✅ Document downloaded and decrypted successfully!');
      setTimeout(() => setSuccess(''), 3000);
    } catch (err) {
      console.error('Download error:', err);
      setError('Failed to download document: ' + (err.response?.data?.error || err.message));
      setTimeout(() => setError(''), 5000);
    }
  };

  const handleDelete = async (documentId) => {
    if (!window.confirm('Are you sure you want to delete this document? This action cannot be undone.')) {
      return;
    }

    try {
      await documentService.deleteDocument(documentId);
      setSuccess('✅ Document deleted successfully!');
      fetchDocuments();
      setTimeout(() => setSuccess(''), 3000);
    } catch (err) {
      setError('Failed to delete document');
    }
  };

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  const formatFileSize = (bytes) => {
    if (bytes === 0) return '0 Bytes';
    const k = 1024;
    const sizes = ['Bytes', 'KB', 'MB', 'GB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return Math.round(bytes / Math.pow(k, i) * 100) / 100 + ' ' + sizes[i];
  };

  const formatDate = (dateString) => {
    return new Date(dateString).toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  };

  const getFileIcon = (filename) => {
    const ext = filename.split('.').pop().toLowerCase();
    const icons = {
      'pdf': '📄',
      'doc': '📝',
      'docx': '📝',
      'txt': '📝',
      'jpg': '🖼️',
      'jpeg': '🖼️',
      'png': '🖼️',
      'gif': '🖼️',
      'zip': '🗜️',
      'rar': '🗜️',
      'mp4': '🎥',
      'mp3': '🎵',
      'xlsx': '📊',
      'xls': '📊',
      'ppt': '📊',
      'pptx': '📊',
    };
    return icons[ext] || '📎';
  };

  return (
    <div className="dashboard">
      {/* Header */}
      <div className="dashboard-header">
        <div className="header-content">
          <div className="header-left">
            <h1>🔒 Secure Document Vault</h1>
            <p className="subtitle">All files are encrypted with AES-256</p>
          </div>
          <div className="user-info">
            <div className="user-avatar">
              {user?.username?.charAt(0).toUpperCase()}
            </div>
            <div className="user-details">
              <span className="username">Welcome, {user?.username}!</span>
              <button onClick={handleLogout} className="btn btn-secondary btn-sm">
                🚪 Logout
              </button>
            </div>
          </div>
        </div>
      </div>

      <div className="dashboard-content">
        {/* Global Messages */}
        {error && <div className="error">{error}</div>}
        {success && <div className="success">{success}</div>}

        {/* Upload Section */}
        <div className="upload-section card">
          <h2>📤 Upload New Document</h2>
          <form onSubmit={handleUpload} className="upload-form">
            <div className="form-group">
              <label htmlFor="fileInput">
                <span className="label-icon">📁</span> Select File
              </label>
              <input
                id="fileInput"
                type="file"
                onChange={handleFileSelect}
                disabled={loading}
                className="file-input"
              />
              {selectedFile && (
                <div className="file-info">
                  <span className="file-icon">{getFileIcon(selectedFile.name)}</span>
                  <div className="file-details">
                    <p className="file-name">{selectedFile.name}</p>
                    <p className="file-size">{formatFileSize(selectedFile.size)}</p>
                  </div>
                </div>
              )}
            </div>
            
            <div className="form-group">
              <label htmlFor="description">
                <span className="label-icon">📝</span> Description (Optional)
              </label>
              <textarea
                id="description"
                value={description}
                onChange={(e) => setDescription(e.target.value)}
                placeholder="Add a description for your document..."
                rows="3"
                disabled={loading}
              />
            </div>
            
            <button type="submit" className="btn btn-primary" disabled={loading || !selectedFile}>
              {loading ? '⏳ Uploading & Encrypting...' : '🔐 Upload & Encrypt'}
            </button>
          </form>
        </div>

        {/* Documents Section */}
        <div className="documents-section">
          <div className="section-header">
            <h2>📚 Your Documents ({documents.length})</h2>
            <button onClick={fetchDocuments} className="btn btn-secondary btn-sm" disabled={fetchingDocs}>
              {fetchingDocs ? '⏳' : '🔄'} Refresh
            </button>
          </div>
          
          {fetchingDocs ? (
            <div className="loading">
              <div className="spinner"></div>
              <p>Loading your documents...</p>
            </div>
          ) : documents.length === 0 ? (
            <div className="empty-state card">
              <div className="empty-icon">📭</div>
              <h3>No documents yet</h3>
              <p>Upload your first document above to get started!</p>
            </div>
          ) : (
            <div className="documents-grid">
              {documents.map((doc) => (
                <div key={doc.id} className="document-card card">
                  <div className="document-header">
                    <div className="document-icon-large">
                      {getFileIcon(doc.originalFilename || doc.filename)}
                    </div>
                    {doc.encrypted && (
                      <div className="encrypted-badge" title="Encrypted with AES-256">
                        🔐
                      </div>
                    )}
                  </div>
                  
                  <div className="document-info">
                    <h3 className="document-title">{doc.originalFilename || doc.filename}</h3>
                    {doc.description && (
                      <p className="document-description">{doc.description}</p>
                    )}
                    <div className="document-meta">
                      <span title="File Size">💾 {formatFileSize(doc.fileSize)}</span>
                      <span title="Upload Date">📅 {formatDate(doc.uploadDate)}</span>
                      {doc.contentType && (
                        <span title="File Type">📋 {doc.contentType.split('/')[1]}</span>
                      )}
                    </div>
                  </div>
                  
                  <div className="document-actions">
                    <button
                      onClick={() => handleDownload(doc.id, doc.originalFilename || doc.filename)}
                      className="btn btn-primary btn-sm"
                      title="Download & Decrypt"
                    >
                      ⬇️ Download
                    </button>
                    <button
                      onClick={() => handleDelete(doc.id)}
                      className="btn btn-danger btn-sm"
                      title="Delete Document"
                    >
                      🗑️ Delete
                    </button>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default Dashboard;






