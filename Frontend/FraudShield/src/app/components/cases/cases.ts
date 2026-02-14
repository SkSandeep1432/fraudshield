import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { BehaviorSubject, Observable, Subscription, combineLatest, map, startWith } from 'rxjs';

// Models & Services
import { Case } from '../../models/Case';
import { CasesService } from '../../services/Cases/cases-services';
import { UsersService } from '../../services/Users/users-service';
import { ClaimsService } from '../../services/Claims/claims-service';
import { CASE_STATUS } from '../../services/constants';

@Component({
  selector: 'app-cases',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './cases.html',
  styleUrls: ['./cases.css'],
})
export class Cases implements OnInit, OnDestroy {
  // Streams
  public filteredCases$!: Observable<Case[]>;
  private investigators$!: Observable<Investigator[]>;
  
  // Filter Subjects
  private investigatorFilter$ = new BehaviorSubject<number | 'ALL' | 'UNASSIGNED'>('ALL');
  private statusFilter$ = new BehaviorSubject<Case['status'] | 'ALL'>('ALL');

  // UI Data
  public availableInvestigators: Investigator[] = [];
  CASE_STATUS = CASE_STATUS;
  public availableStatuses: Case['status'][] = [
    CASE_STATUS.OPEN,
    CASE_STATUS.PENDING,
    CASE_STATUS.COMPLETED,
  ];

  public selectedInvestigator: number | 'ALL' | 'UNASSIGNED' = 'ALL';
  public selectedStatus: Case['status'] | 'ALL' = 'ALL';

  // Modal State
  public selectedCase: Case | null = null;
  public investigatorInput: number | null = null;

  private subs = new Subscription();

  constructor(
    public casesService: CasesService,
    private usersService: UsersService,
    private ClaimsService: ClaimsService
  ) {}

  ngOnInit(): void {
    // 1. Create the investigator stream
    this.investigators$ = this.usersService.getInvestigators().pipe(
      map(list => list.map(u => ({ id: u.id!, name: u.name }))),
      startWith([]) 
    );

    // 2. Reactive Filtering Logic (Now includes Investigators)
    this.filteredCases$ = combineLatest([
      this.casesService.allCases$,
      this.investigatorFilter$,
      this.statusFilter$,
      this.investigators$ 
    ]).pipe(
      map(([cases, invFilter, statFilter, investigators]) => {
        
        this.availableInvestigators = investigators;

        if (!cases) return [];

        // Apply Filtering
        let filtered = cases.filter(c => {
          const investigatorMatch =
            invFilter === 'ALL' ||
            (invFilter === 'UNASSIGNED' && !c.investigatorId) ||
            (c.investigatorId === invFilter);

          const statusMatch = statFilter === 'ALL' || c.status === statFilter;
          return investigatorMatch && statusMatch;
        });

        // Apply Sorting
        return filtered.sort((a, b) => {
          const aPriority = (a.status === CASE_STATUS.OPEN || a.status === CASE_STATUS.PENDING) ? 0 : 1;
          const bPriority = (b.status === CASE_STATUS.OPEN || b.status === CASE_STATUS.PENDING) ? 0 : 1;
          if (aPriority !== bPriority) return aPriority - bPriority;
          return (b.caseId || 0) - (a.caseId || 0);
        });
      })
    );
  }

  ngOnDestroy(): void {
    this.subs.unsubscribe();
  }

  // Filter Event Handlers 
  updateInvestigatorFilter(event: Event): void {
    const value = (event.target as HTMLSelectElement).value;

    this.selectedInvestigator = (value === 'ALL' || value === 'UNASSIGNED') ? value : Number(value);
    this.investigatorFilter$.next(this.selectedInvestigator);
  }

  updateStatusFilter(event: Event): void {
    const value = (event.target as HTMLSelectElement).value;
    this.selectedStatus = value as Case['status'] | 'ALL';
    this.statusFilter$.next(this.selectedStatus);
  }

  // Modal Logic
  openAssignModal(caseItem: Case): void {
    this.selectedCase = caseItem;
    this.investigatorInput = caseItem.investigatorId ?? null;
    
    const modalElement = document.getElementById('assignModal');
    if (modalElement) {
      const modalInstance = new bootstrap.Modal(modalElement);
      modalInstance.show();
    }
  }

  saveInvestigator(): void {
    if (!this.selectedCase || !this.selectedCase.caseId) return;
    this.casesService.assignInvestigator(this.selectedCase.caseId, this.investigatorInput).subscribe({
      next: () => {
        this.closeAssignModal();
        this.casesService.loadCases();
        this.ClaimsService.loadClaims();
      }
    });
    
  }

  closeAssignModal(): void {
    const modalElement = document.getElementById('assignModal');
    if (modalElement) {
      const modalInstance = bootstrap.Modal.getInstance(modalElement) || new bootstrap.Modal(modalElement);
      modalInstance.hide();
    }
    this.selectedCase = null;
    this.investigatorInput = null;
  }

  // Helper Functions
  getInvestigatorName(id: number | null): string {
    if (!id) return 'Unassigned'; 
    const inv = this.availableInvestigators.find(i => i.id === id);
    return inv ? inv.name : `ID: ${id}`;
  }

  trackByCaseId(index: number, caseItem: Case): number {
    return caseItem.caseId; 
  }
}


interface Investigator {
  id: number;
  name: string;
}

declare var bootstrap: any;