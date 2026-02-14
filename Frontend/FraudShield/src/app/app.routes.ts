import { Routes } from '@angular/router';
import { Login } from './components/login/login';
import { Admin } from './components/admin/admin';
import { Investigator } from './components/investigator/investigator';
import { Register } from './components/register/register';
import { FraudReport } from './components/reports/report';
import { adminGuard } from './guards/admin/admin-guard';
import { investigatorGuard } from './guards/investigator/investigator-guard';
import { Dashboard } from './components/dashboard/dashboard';
import { RuleManagement } from './components/rule-management/rule-management';
import { Cases } from './components/cases/cases';
import { RiskScoreComponent } from './components/risk-score/risk-score';
import { UploadClaims } from './components/upload-claims/upload-claims';

export const routes: Routes = [
    {
        path:'', component:Login
    },
    {
        path:'login', component:Login
    },
    {
        path:'register', component:Register
    },
    {
        path:'admin',component:Admin,
        children: [
            {path: '', component: Dashboard},
            {path:'report',component:FraudReport},
            {path:'rule-management',component:RuleManagement},
            {path:'cases',component:Cases},
            {path:'risk-score',component:RiskScoreComponent},
            {path:'upload-claims',component:UploadClaims},
        ],
        canActivate: [adminGuard]

    },
    {
        path:'investigator',component:Investigator,
        canActivate:[investigatorGuard]
    }
];