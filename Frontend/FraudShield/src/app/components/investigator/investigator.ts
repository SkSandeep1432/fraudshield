import { Component, inject, OnInit, OnDestroy, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { CasesService } from '../../services/Cases/cases-services';
import { InvestigatorService } from '../../services/Investigator/investigator-service';
import { Case } from '../../models/Case';
import { CASE_STATUS } from '../../services/constants';
import { ClaimsService } from '../../services/Claims/claims-service';

@Component({
  selector: 'app-investigator',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './investigator.html',
  styleUrls: ['./investigator.css'],
})
export class Investigator implements OnInit, OnDestroy {

  allInvestigatorCases: Case[] = [];
  filteredCases: Case[] = [];

  selectedFilter: string = 'all';

  selectedCase: Case | null = null;

  totalCases = 0;
  openCases = 0;
  pendingCases = 0;
  completedCases = 0;

  formData = {
    caseId: 0,
    resolutionNotes: '',
    fraud: false
  };

  logoutLabel = 'Logout';
  public CASE_STATUS = CASE_STATUS;

  private destroy$ = new Subject<void>();
  private casesService = inject(CasesService);
  private claimsService = inject(ClaimsService);
  private investigatorService = inject(InvestigatorService);

  constructor(private cdr:ChangeDetectorRef) {}

  ngOnInit(): void {
    console.debug(this.investigatorService.getAssignedCases())
    this.investigatorService.getAssignedCases()
      .pipe(takeUntil(this.destroy$))
      .subscribe(cases => {
        this.allInvestigatorCases = this.sortCases(cases);
        this.updateCounts();
        this.applyFilter(this.selectedFilter);
        this.cdr.detectChanges();
      });
  }

  private sortCases(cases: Case[]): Case[] {
    return cases.sort((a, b) => {

      // 1️⃣ Pending cases first
      if (a.status === CASE_STATUS.PENDING && b.status !== CASE_STATUS.PENDING) return -1;
      if (a.status !== CASE_STATUS.PENDING && b.status === CASE_STATUS.PENDING) return 1;

      // 2️⃣ Sort by caseID (numeric) descending
      const idA = Number(a.caseId);
      const idB = Number(b.caseId);

      return idB - idA;
    });
  }


  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  private updateCounts(): void {
    this.totalCases = this.allInvestigatorCases.length;
    this.openCases = this.allInvestigatorCases.filter(c => c.status === CASE_STATUS.OPEN).length;
    this.pendingCases = this.allInvestigatorCases.filter(c => c.status === CASE_STATUS.PENDING).length;
    this.completedCases = this.allInvestigatorCases.filter(c => c.status === CASE_STATUS.COMPLETED).length;
  }

  applyFilter(status: string): void {
    this.selectedFilter = status;
    this.filteredCases =
      status === 'all' ? this.allInvestigatorCases : this.allInvestigatorCases.filter(c => c.status === status);
  }

  editCase(caseId: number): void {
    const caseItem = this.allInvestigatorCases.find(c => c.caseId === caseId);
    if (caseItem) {
      this.formData.caseId = caseItem.caseId ?? 0;
      this.formData.resolutionNotes = caseItem.resolutionNotes ?? '';
      this.formData.fraud = caseItem.fraud ?? false;
    }
  }

  submitCase(): void {
    if (!this.formData.caseId) return;

    this.casesService.updateCaseAfterInvestigation(
      this.formData.caseId,
      this.formData.fraud,
      this.formData.resolutionNotes
    ).subscribe({
      next: () => {
        this.investigatorService.getAssignedCases()
          .pipe(takeUntil(this.destroy$))   
          .subscribe(cases => {
            this.allInvestigatorCases = this.sortCases(cases);
            this.updateCounts();
            this.applyFilter(this.selectedFilter);
            this.cdr.detectChanges();
          });
          this.casesService.loadCases();
          this.claimsService.loadClaims();
      } 
    });

    this.formData = { caseId: 0, resolutionNotes: '', fraud: false };
  }

  viewCaseDetails(caseItem: Case): void {
    this.selectedCase = caseItem;
  }

  logout(): void {
    localStorage.removeItem('loggedInUser');
    window.location.href = '/login';
  }
}
