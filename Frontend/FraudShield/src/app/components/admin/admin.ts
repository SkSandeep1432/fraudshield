import { Component } from '@angular/core';
import { RouterOutlet } from "@angular/router";
import { Sidebar } from '../sidebar/sidebar';

@Component({
  selector: 'app-admin',
  standalone: true, 
  imports: [Sidebar, RouterOutlet],
  templateUrl: './admin.html',
  styleUrls: ['./admin.css'],
})
export class Admin {

}