import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { UsersService } from '../../services/Users/users-service';

@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [
    CommonModule,
    RouterLink,
    RouterLinkActive  
  ],
  templateUrl: './sidebar.html',
  styleUrls: ['./sidebar.css'], 
})
export class Sidebar {

  constructor(private usersService: UsersService) {}

  logout(): void {
    this.usersService.logoutUser();
    window.location.reload();
  }
}
