import { Injectable } from '@angular/core';
import { Claim } from '../../models/Claim';
import { BehaviorSubject, Observable, map,lastValueFrom } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { CLAIM_STATUS } from '../constants';

@Injectable({
  providedIn: 'root',
})
export class ClaimsService {
  private readonly apiUrl = 'http://localhost:8080/claim';
  private _claims = new BehaviorSubject<Claim[]>([]);
  public readonly claims$ = this._claims.asObservable();

  /** Dashboard counters */
  public readonly totalClaims$ = this.claims$.pipe(map(claims => claims.length));
  public readonly totalPendingClaims$ = this.claims$.pipe(
    map(claims => claims.filter(c => c.status === CLAIM_STATUS.PENDING).length)
  );
  public readonly totalApprovedClaims$ = this.claims$.pipe(
    map(claims => claims.filter(c => c.status === CLAIM_STATUS.APPROVED).length)
  );
  public readonly totalRejectedClaims$ = this.claims$.pipe(
    map(claims => claims.filter(c => c.status === CLAIM_STATUS.REJECTED).length)
  );
  public readonly totalFraudClaims$ = this.claims$.pipe(
    map(claims => claims.filter(c => c.status === CLAIM_STATUS.FRAUD_DETECTED).length)
  );

  constructor(
    private http: HttpClient,
  ) {
    this.loadClaims();
  }

  // Load all claims

  loadClaims(): void {
    this.http.get<Claim[]>(this.apiUrl).subscribe({
      next: (res) => {
        this._claims.next(res?.map(c => ({ ...c })) || []);
      },
    });
  }

  uploadClaimsFile(file: File): Promise<any> {
    const formData = new FormData();
    formData.append('file', file);

    // We remove the .subscribe() here and use lastValueFrom
    const upload$ = this.http.post<any>(this.apiUrl + '/upload', formData);
    
    return lastValueFrom(upload$);
  }

  // Get claims as observable 
  getClaims(): Observable<Claim[]> {
    return this.claims$;
  }

}


