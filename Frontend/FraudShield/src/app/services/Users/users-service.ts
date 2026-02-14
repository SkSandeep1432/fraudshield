import { Injectable } from '@angular/core';
import { User } from '../../models/Users';
import { Router } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { lastValueFrom, Observable } from 'rxjs';
import { AuthService } from '../Auth/auth-service';

interface AuthResponse {
  userId: number;
  role: string;
  message?: string;
  token?: string;
}

@Injectable({
  providedIn: 'root',
})
export class UsersService {
  private readonly authApi = 'http://localhost:8080/auth';
  private readonly usersApi = 'http://localhost:8080/users';

  constructor(private router: Router, private http: HttpClient, private auth: AuthService) {}

  /**
   * Login: calls POST /auth/login and stores token + minimal user info in localStorage
   */
  async login(email: string, password: string): Promise<AuthResponse | null> {
    try {
      const response$ = this.http.post<AuthResponse>(`${this.authApi}/login`, { email, password });
      const authData = await lastValueFrom(response$);
      console.log('Login response:', authData);

      if (authData && authData.token) {
        // store token and minimal user info
        this.auth.setToken(authData.token);
        localStorage.setItem('userRole', authData.role || '');
        // store minimal user object
        const minimal = { email, role: authData.role, id: authData.userId } as Partial<User>;
        localStorage.setItem('loggedInUser', JSON.stringify(minimal));
      }

      return authData;
    } catch (err) {
      console.error('Login failed:', err);
      return null;
    }
  }

  /** Register new user with backend */
  register(user: Partial<User>): Observable<any> {
    console.log('Registering user:', user);
    return this.http.post(`${this.authApi}/register`, user,{ 
      responseType: 'text' 
    });
  }

  /** Fetch investigators from backend (requires token via interceptor) */
  getInvestigators(): Observable<User[]> {
    this.http.get<User[]>(`${this.usersApi}/invest`).subscribe({
      next: (data) => {
        console.log('Fetched investigators:', data);
      },
      error: (err) => {
        console.error('Failed to fetch investigators:', err);
      }
    });
    return this.http.get<User[]>(`${this.usersApi}/invest`);
  }

  /** Get logged-in user from localStorage */
  getLoggedInUser(): User | null {
    if (typeof window !== 'undefined' && window.localStorage) {
      const raw = localStorage.getItem('loggedInUser');
      if (!raw) return null;
      try {
        return JSON.parse(raw) as User;
      } catch {
        return null;
      }
    }
    return null;
  }

  logoutUser(): void {
    this.auth.clearToken();
    if (typeof window !== 'undefined' && window.localStorage) {
      localStorage.removeItem('loggedInUser');
      localStorage.removeItem('userRole');
    }
    this.router.navigateByUrl('/login');
  }
}
