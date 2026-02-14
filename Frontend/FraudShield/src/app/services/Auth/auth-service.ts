import { Injectable } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class AuthService {
  constructor() {}

  getToken(): string | null {
    if (typeof window === 'undefined') return null;
    return localStorage.getItem('authToken');
  }

  setToken(token: string) {
    if (typeof window === 'undefined') return;
    localStorage.setItem('authToken', token);
  }

  clearToken() {
    if (typeof window === 'undefined') return;
    localStorage.removeItem('authToken');
    if (typeof window !== 'undefined' && window.localStorage) {
      localStorage.removeItem('loggedInUser');
      localStorage.removeItem('userRole');
    }
  }
}
