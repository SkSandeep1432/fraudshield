export type StatusType = 'info' | 'success' | 'error';

export interface Status {
  message: string;
  type: StatusType;
}

export interface UploadResponse {
  successCount: number;
  failureCount: number;
  message: string;
}
