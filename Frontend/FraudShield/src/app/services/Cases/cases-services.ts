import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { Case } from '../../models/Case';
import { CASE_STATUS } from '../constants';

@Injectable({
  providedIn: 'root',
})
export class CasesService {
  private readonly casesApi = 'http://localhost:8080/cases';
  private casesSubject = new BehaviorSubject<Case[]>([]);
  public allCases$ = this.casesSubject.asObservable();


  constructor(private http: HttpClient) {
    this.loadCases();
  }

  public loadCases(): void {
    this.http.get<Case[]>(this.casesApi).subscribe({
      next: (cases) => {
        this.casesSubject.next(cases || []);
      },
    });
  }

  createCase():Observable<String>{
    return this.http.post<String>(this.casesApi + '/create', {},{ 
      responseType: 'text' as 'json'
    });
  }


  /** Assign investigator (sets case status to Pending) */
  assignInvestigator(caseId: number, investigatorId: number | null): Observable<String> {
    const patch: Partial<Case> = { investigatorId, status: CASE_STATUS.PENDING };
    return this.http.patch<String>(`${this.casesApi}/${caseId}/assign/${investigatorId}`,null,{
      responseType: 'text' as 'json'
    });
  }

  updateCaseAfterInvestigation(caseId: number, fraud: boolean, resolutionNotes?: string): Observable<String> {
    const patch: Partial<Case> = { fraud };
    if (resolutionNotes !== undefined) {
      patch.resolutionNotes = resolutionNotes;
    }

    return this.http.patch<String>(`${this.casesApi}/${caseId}/investigate`, {fraud,resolutionNotes}, {
      responseType: 'text' as 'json'
    });
  }


  getCases(): Case[] {
    return this.casesSubject.value;
  }
}
