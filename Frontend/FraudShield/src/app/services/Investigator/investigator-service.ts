import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { Case } from '../../models/Case';
import { HttpClient } from '@angular/common/http';

@Injectable({
  providedIn: 'root',
})
export class InvestigatorService {

  constructor(private http: HttpClient) {}

  private getActiveUserId(): number | null {
    const activeUser = localStorage.getItem('loggedInUser');
    if (!activeUser) return null;
    try {
      return JSON.parse(activeUser).id;
    } catch {
      return null;
    }
  }

  getAssignedCases(): Observable<Case[]> {
    const userId = this.getActiveUserId();
    if (userId === null) {
      throw new Error('No active user found');
    }
    return this.http.get<Case[]>(`http://localhost:8080/cases/investigator/${userId}`).pipe(
      map(cases => cases || [])
    );
  }
}
