import React, { useState, useEffect, useRef } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { useNavigate, useParams } from 'react-router-dom';
import { forwardEmailAsync, fetchEmailById, clearForwardStatus, clearCurrentEmail } from '../../features/email/emailsSlice';
import { Box, Typography, TextField, Button, Chip, Paper, Alert, IconButton, Collapse } from '@mui/material';
import CloseIcon from '@mui/icons-material/Close';
import SendIcon from '@mui/icons-material/Send';
import ExpandMoreIcon from '@mui/icons-material/ExpandMore';
import ExpandLessIcon from '@mui/icons-material/ExpandLess';
import { toast } from 'react-toastify';
import 'react-toastify/dist/ReactToastify.css';
import DOMPurify from 'dompurify';

// DI CHUYỂN COMPONENT NÀY RA NGOÀI
const RecipientInput = ({ 
  type, 
  label, 
  inputRef, 
  formData, 
  inputValues, 
  handleInputChange, 
  handleKeyDown, 
  handlePaste, 
  handleBlur, 
  handleRemoveRecipient 
}) => (
  <Box sx={{ mb: 1 }}>
    <Box sx={{ 
      display: 'flex', 
      alignItems: 'flex-start',
      borderBottom: '1px solid #e0e0e0',
      pb: 1,
      '&:focus-within': {
        borderBottom: '2px solid #1976d2',
      }
    }}>
      <Typography 
        sx={{ 
          minWidth: 60, 
          pt: 1, 
          color: '#666',
          fontSize: '0.95rem',
          fontWeight: 500
        }}
      >
        {label}
      </Typography>
      <Box sx={{ flex: 1, display: 'flex', flexWrap: 'wrap', gap: 0.5, alignItems: 'center' }}>
        {formData[type].map((email, index) => (
          <Chip
            key={index}
            label={email}
            onDelete={() => handleRemoveRecipient(type, email)}
            size="small"
            sx={{
              bgcolor: '#e8f0fe',
              color: '#1967d2',
              '& .MuiChip-deleteIcon': {
                color: '#1967d2',
                '&:hover': {
                  color: '#1558b0',
                }
              }
            }}
          />
        ))}
        <input
          ref={inputRef}
          type="text"
          value={inputValues[type]}
          onChange={(e) => handleInputChange(type, e.target.value)}
          onKeyDown={(e) => handleKeyDown(type, e)}
          onPaste={(e) => handlePaste(type, e)}
          onBlur={() => handleBlur(type)}
          placeholder={formData[type].length === 0 ? "Nhập hoặc paste email..." : ""}
          style={{
            flex: 1,
            minWidth: '200px',
            border: 'none',
            outline: 'none',
            padding: '8px 4px',
            fontSize: '0.95rem',
            fontFamily: 'inherit',
          }}
        />
      </Box>
    </Box>
  </Box>
);

const ForwardEmail = () => {
  const { emailId } = useParams();
  const dispatch = useDispatch();
  const navigate = useNavigate();
  const { currentEmail, status, error, forwardStatus, forwardError } = useSelector((state) => state.emails);

  const [formData, setFormData] = useState({
    to: [],
    cc: [],
    bcc: [],
    additionalMessage: '',
  });

  const [inputValues, setInputValues] = useState({
    to: '',
    cc: '',
    bcc: '',
  });

  const [showCc, setShowCc] = useState(false);
  const [showBcc, setShowBcc] = useState(false);
  const [showOriginal, setShowOriginal] = useState(true);

  const toInputRef = useRef(null);
  const ccInputRef = useRef(null);
  const bccInputRef = useRef(null);

  useEffect(() => {
    dispatch(fetchEmailById(emailId));
    return () => {
      dispatch(clearCurrentEmail());
    };
  }, [dispatch, emailId]);

  useEffect(() => {
    if (forwardStatus === 'succeeded') {
      toast.success('Email đã được chuyển tiếp thành công!');
      dispatch(clearForwardStatus());
      navigate('/inbox', { replace: true });
    }
  }, [forwardStatus, navigate, dispatch]);

  // Validate email
  const isValidEmail = (email) => {
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    return emailRegex.test(email.trim());
  };

  // Extract emails from text (paste support)
  const extractEmails = (text) => {
    const emailRegex = /[^\s@]+@[^\s@]+\.[^\s@]+/g;
    const matches = text.match(emailRegex);
    return matches ? matches.filter(isValidEmail) : [];
  };

  // Handle input change and auto-add on comma, semicolon, space, or Enter
  const handleInputChange = (type, value) => {
    setInputValues(prev => ({ ...prev, [type]: value }));

    // Check for delimiters or paste
    const delimiters = [',', ';', ' ', '\n'];
    const hasDelimiter = delimiters.some(d => value.includes(d));

    if (hasDelimiter) {
      const emails = extractEmails(value);
      if (emails.length > 0) {
        setFormData(prev => ({
          ...prev,
          [type]: [...new Set([...prev[type], ...emails])]
        }));
        setInputValues(prev => ({ ...prev, [type]: '' }));
      }
    }
  };

  // Handle key press (Enter to add)
  const handleKeyDown = (type, e) => {
    if (e.key === 'Enter' && inputValues[type].trim()) {
      e.preventDefault();
      const email = inputValues[type].trim();
      if (isValidEmail(email)) {
        setFormData(prev => ({
          ...prev,
          [type]: [...prev[type], email]
        }));
        setInputValues(prev => ({ ...prev, [type]: '' }));
      } else {
        toast.error('Email không hợp lệ');
      }
    } else if (e.key === 'Backspace' && !inputValues[type] && formData[type].length > 0) {
      // Remove last chip on backspace when input is empty
      setFormData(prev => ({
        ...prev,
        [type]: prev[type].slice(0, -1)
      }));
    }
  };

  // Handle paste
  const handlePaste = (type, e) => {
    e.preventDefault();
    const pastedText = e.clipboardData.getData('text');
    const emails = extractEmails(pastedText);
    
    if (emails.length > 0) {
      setFormData(prev => ({
        ...prev,
        [type]: [...new Set([...prev[type], ...emails])]
      }));
      setInputValues(prev => ({ ...prev, [type]: '' }));
      toast.success(`Đã thêm ${emails.length} email`);
    }
  };

  // Handle blur (add email when focus lost)
  const handleBlur = (type) => {
    if (inputValues[type].trim() && isValidEmail(inputValues[type].trim())) {
      setFormData(prev => ({
        ...prev,
        [type]: [...prev[type], inputValues[type].trim()]
      }));
      setInputValues(prev => ({ ...prev, [type]: '' }));
    }
  };

  const handleRemoveRecipient = (type, email) => {
    setFormData(prev => ({
      ...prev,
      [type]: prev[type].filter(e => e !== email)
    }));
  };

  const handleForward = async (e) => {
    e.preventDefault();
    if (formData.to.length === 0) {
      toast.error('Vui lòng thêm ít nhất một người nhận');
      toInputRef.current?.focus();
      return;
    }

    const forwardData = {
      toEmails: formData.to,
      ccEmails: formData.cc.length > 0 ? formData.cc : null,
      bccEmails: formData.bcc.length > 0 ? formData.bcc : null,
      additionalMessage: formData.additionalMessage || null,
    };

    dispatch(forwardEmailAsync({ emailId, forwardData }));
  };

  if (status === 'loading') {
    return (
      <Box sx={{ display: 'flex', justifyContent: 'center', alignItems: 'center', height: '100vh' }}>
        <Typography>Đang tải email...</Typography>
      </Box>
    );
  }

  if (status === 'failed') {
    return (
      <Box sx={{ maxWidth: 800, mx: 'auto', p: 3 }}>
        <Alert severity="error">{error}</Alert>
      </Box>
    );
  }

  return (
    <Box sx={{ maxWidth: 900, mx: 'auto', p: 3, bgcolor: '#f5f5f5', minHeight: '100vh' }}>
      <Paper elevation={2} sx={{ borderRadius: 2, overflow: 'hidden' }}>
        {/* Header */}
        <Box sx={{ 
          bgcolor: '#1976d2', 
          color: 'white', 
          p: 2,
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between'
        }}>
          <Typography variant="h6" sx={{ fontWeight: 600 }}>
            Chuyển tiếp Email
          </Typography>
          <IconButton 
            size="small" 
            onClick={() => navigate('/inbox')}
            sx={{ color: 'white' }}
          >
            <CloseIcon />
          </IconButton>
        </Box>

        {/* Form */}
        <Box sx={{ p: 3 }}>
          {/* Recipients */}
          <RecipientInput 
            type="to" 
            label="Đến" 
            inputRef={toInputRef}
            formData={formData}
            inputValues={inputValues}
            handleInputChange={handleInputChange}
            handleKeyDown={handleKeyDown}
            handlePaste={handlePaste}
            handleBlur={handleBlur}
            handleRemoveRecipient={handleRemoveRecipient}
          />
          
          {/* CC/BCC Toggle */}
          {!showCc && !showBcc && (
            <Box sx={{ mb: 2 }}>
              <Button 
                size="small" 
                onClick={() => setShowCc(true)}
                sx={{ textTransform: 'none', mr: 1 }}
              >
                Cc
              </Button>
              <Button 
                size="small" 
                onClick={() => setShowBcc(true)}
                sx={{ textTransform: 'none' }}
              >
                Bcc
              </Button>
            </Box>
          )}

          {showCc && (
            <RecipientInput 
              type="cc" 
              label="Cc" 
              inputRef={ccInputRef}
              formData={formData}
              inputValues={inputValues}
              handleInputChange={handleInputChange}
              handleKeyDown={handleKeyDown}
              handlePaste={handlePaste}
              handleBlur={handleBlur}
              handleRemoveRecipient={handleRemoveRecipient}
            />
          )}

          {showBcc && (
            <RecipientInput 
              type="bcc" 
              label="Bcc" 
              inputRef={bccInputRef}
              formData={formData}
              inputValues={inputValues}
              handleInputChange={handleInputChange}
              handleKeyDown={handleKeyDown}
              handlePaste={handlePaste}
              handleBlur={handleBlur}
              handleRemoveRecipient={handleRemoveRecipient}
            />
          )}

          {/* Additional Message */}
          <TextField
            fullWidth
            multiline
            rows={6}
            value={formData.additionalMessage}
            onChange={(e) => setFormData({ ...formData, additionalMessage: e.target.value })}
            placeholder="Thêm tin nhắn..."
            variant="outlined"
            sx={{ 
              mt: 2,
              '& .MuiOutlinedInput-root': {
                '&:hover fieldset': {
                  borderColor: '#1976d2',
                },
              }
            }}
          />

          {/* Original Email */}
          {currentEmail && (
            <Box sx={{ mt: 3 }}>
              <Box 
                sx={{ 
                  display: 'flex', 
                  alignItems: 'center', 
                  cursor: 'pointer',
                  mb: 1,
                  '&:hover': { bgcolor: '#f0f0f0' },
                  p: 1,
                  borderRadius: 1
                }}
                onClick={() => setShowOriginal(!showOriginal)}
              >
                <Typography variant="subtitle2" color="text.secondary" sx={{ flex: 1 }}>
                  Email gốc
                </Typography>
                {showOriginal ? <ExpandLessIcon /> : <ExpandMoreIcon />}
              </Box>
              
              <Collapse in={showOriginal}>
                <Paper 
                  variant="outlined" 
                  sx={{ 
                    p: 2, 
                    bgcolor: '#fafafa',
                    borderLeft: '3px solid #1976d2'
                  }}
                >
                  <Typography variant="body2" color="text.secondary" sx={{ mb: 0.5 }}>
                    <strong>Từ:</strong> {currentEmail.senderEmail}
                  </Typography>
                  <Typography variant="body2" color="text.secondary" sx={{ mb: 0.5 }}>
                    <strong>Ngày:</strong> {new Date(currentEmail.createdAt).toLocaleString('vi-VN')}
                  </Typography>
                  <Typography variant="body2" color="text.secondary" sx={{ mb: 1 }}>
                    <strong>Tiêu đề:</strong> {currentEmail.subject}
                  </Typography>
                  
                  <Box
                    sx={{
                      mt: 2,
                      p: 2,
                      bgcolor: 'white',
                      borderRadius: 1,
                      maxHeight: '300px',
                      overflowY: 'auto',
                      '& img': { maxWidth: '100%', height: 'auto' },
                      '& a': { color: '#1976d2' }
                    }}
                    dangerouslySetInnerHTML={{ 
                      __html: DOMPurify.sanitize(currentEmail.body) 
                    }}
                  />
                </Paper>
              </Collapse>
            </Box>
          )}

          {/* Error Alert */}
          {forwardError && (
            <Alert severity="error" sx={{ mt: 2 }}>
              {forwardError}
            </Alert>
          )}

          {/* Action Buttons */}
          <Box sx={{ 
            display: 'flex', 
            justifyContent: 'space-between', 
            alignItems: 'center',
            mt: 3,
            pt: 2,
            borderTop: '1px solid #e0e0e0'
          }}>
            <Typography variant="caption" color="text.secondary">
              💡 Mẹo: Paste nhiều email cùng lúc hoặc nhấn Enter để thêm
            </Typography>
            <Box sx={{ display: 'flex', gap: 1 }}>
              <Button
                variant="outlined"
                onClick={() => navigate('/inbox')}
                sx={{ textTransform: 'none' }}
              >
                Hủy
              </Button>
              <Button
                variant="contained"
                onClick={handleForward}
                disabled={forwardStatus === 'loading'}
                startIcon={<SendIcon />}
                sx={{ 
                  textTransform: 'none',
                  bgcolor: '#1976d2',
                  '&:hover': {
                    bgcolor: '#1565c0',
                  }
                }}
              >
                {forwardStatus === 'loading' ? 'Đang gửi...' : 'Chuyển tiếp'}
              </Button>
            </Box>
          </Box>
        </Box>
      </Paper>
    </Box>
  );
};

export default ForwardEmail;