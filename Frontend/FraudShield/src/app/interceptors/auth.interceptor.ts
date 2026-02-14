import { Injectable } from '@angular/core';
import {
  HttpInterceptor, HttpRequest, HttpHandler, HttpEvent, HttpErrorResponse
} from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { AuthService } from '../services/Auth/auth-service';
import { Router } from '@angular/router';

@Injectable()
export class AuthInterceptor implements HttpInterceptor {
  constructor(private authService: AuthService, private router: Router) {}

  intercept(req: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    const token = this.authService.getToken();

    // Clone request and add Header if token exists
    const authReq = token
      ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
      : req;

    return next.handle(authReq).pipe(
      catchError((error: HttpErrorResponse) => {
        // Check if the error is 401 (Unauthorized)
        if (error.status === 401) {
          console.warn('Token expired or unauthorized. Logging out...');
          
          // Clear LocalStorage and Reset Auth State
          this.authService.clearToken(); 

          //Redirect to login page
          this.router.navigate(['/login'], {
            queryParams: { expired: 'true' }
          });
        }

        // Return the error so the calling service can still handle it if needed
        return throwError(() => error);
      })
    );
  }
}