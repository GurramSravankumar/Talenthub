export function formatDate(value) {
  if (!value) return '—';
  const d = new Date(value);
  if (Number.isNaN(d.getTime())) return String(value);
  return d.toLocaleDateString(undefined, {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
  });
}

export function formatDateTime(value) {
  if (!value) return '—';
  const d = new Date(value);
  if (Number.isNaN(d.getTime())) return String(value);
  return d.toLocaleString(undefined, {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  });
}

export function formatFileSize(bytes) {
  if (!bytes && bytes !== 0) return '—';
  if (bytes < 1024) return `${bytes} B`;
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`;
  return `${(bytes / (1024 * 1024)).toFixed(2)} MB`;
}

export function getInitials(nameOrEmail) {
  if (!nameOrEmail) return 'TH';
  const cleaned = String(nameOrEmail).trim();
  const parts = cleaned.split(/\s+/);
  if (parts.length >= 2) {
    return `${parts[0][0]}${parts[1][0]}`.toUpperCase();
  }
  return cleaned.slice(0, 2).toUpperCase();
}

export function getApplicationBadgeClass(status) {
  switch (status) {
    case 'APPLIED':
      return 'badge badge-sky';
    case 'SCREENING':
    case 'RECRUITER_REVIEW':
      return 'badge badge-violet';
    case 'INTERVIEW':
      return 'badge badge-amber';
    case 'OFFER':
    case 'HIRED':
      return 'badge badge-green';
    case 'REJECTED':
    case 'WITHDRAWN':
      return 'badge badge-red';
    default:
      return 'badge badge-gray';
  }
}

export function getInterviewBadgeClass(status) {
  switch (status) {
    case 'SCHEDULED':
      return 'badge badge-sky';
    case 'RESCHEDULED':
      return 'badge badge-amber';
    case 'COMPLETED':
      return 'badge badge-green';
    case 'CANCELLED':
      return 'badge badge-red';
    default:
      return 'badge badge-gray';
  }
}

/**
 * Carefully validates that a selected file is a real, non-empty PDF
 * before sending it to Spring Boot's ResumeController / AiResumeAnalyzerController.
 */
export async function validatePdfFile(file) {
  if (!file) {
    return { valid: false, error: 'Please select a PDF file.' };
  }

  if (file.size === 0) {
    return { valid: false, error: 'The selected file is empty (0 bytes).' };
  }

  const nameLower = (file.name || '').toLowerCase();
  const isPdfExtension = nameLower.endsWith('.pdf');
  const isPdfMime = !file.type || file.type.toLowerCase() === 'application/pdf';

  if (!isPdfExtension || !isPdfMime) {
    return {
      valid: false,
      error: 'Only PDF resumes (.pdf / application/pdf) are accepted by TalentHub.',
    };
  }

  // Verify PDF magic header (%PDF-) to catch renamed non-PDF files
  try {
    const headerBuffer = await file.slice(0, 5).arrayBuffer();
    const headerText = new TextDecoder('ascii').decode(headerBuffer);
    if (!headerText.startsWith('%PDF-')) {
      return {
        valid: false,
        error: 'This file does not have a valid PDF signature (%PDF-). Please export or save as a genuine PDF.',
      };
    }
  } catch {
    return { valid: false, error: 'Could not read the selected file.' };
  }

  const warning =
    file.size > 1024 * 1024
      ? 'Note: File is larger than 1 MB. Spring Boot default multipart limit is 1 MB unless increased in server configuration.'
      : null;

  return { valid: true, warning };
}
