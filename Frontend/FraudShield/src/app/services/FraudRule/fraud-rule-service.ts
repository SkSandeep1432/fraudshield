import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { FraudRule } from '../../models/FraudRule';
import { RuleViolation } from '../../models/RuleViolation';
import { Observable, BehaviorSubject, switchMap, map, shareReplay} from 'rxjs';


@Injectable({
  providedIn: 'root',
})
export class FraudRuleService {
  private readonly apiRules = 'http://localhost:8080/rules';
  private readonly apiViolations = 'http://localhost:8080/rules/violation';

  constructor(private http: HttpClient) {
    this.refreshRules();
    this.refreshViolations();
  }

  /** Refresh triggers */
  private refreshRules$ = new BehaviorSubject<void>(undefined);
  private refreshViolations$ = new BehaviorSubject<void>(undefined);

  /** Auto-refreshing rule list */
  public rules$ = this.refreshRules$.pipe(
    switchMap(() => this.http.get<FraudRule[]>(this.apiRules))
  );

  /** Manual refresh */
  refreshRules(): void {
    this.refreshRules$.next();
  }

  /** Update rule */
  editRule(updatedRule: FraudRule): Observable<FraudRule> {
    return this.http.patch<FraudRule>(`${this.apiRules}/${updatedRule.ruleID}`, updatedRule);
  }

  public violations$ = this.refreshViolations$.pipe(
    switchMap(() => this.http.get<RuleViolation[]>(this.apiViolations)),
    shareReplay(1)
  );

  /** Manual refresh violations */
  refreshViolations(): void {
    this.refreshViolations$.next();
  }

  /** Apply rules to claims */
  applyRules(
  ): Observable<String> {
    return this.http.post<String>(`${this.apiRules}/apply`, {},{ 
      responseType: 'text' as 'json'
    });
  }

}
