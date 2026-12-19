import { Component } from '@angular/core';
import { NgClass } from '@angular/common';
/**
 * Represents a single statistic displayed on the admin dashboard.
 */
interface DashboardStat {
  title: string;
  value: string;
  description: string;
  icon: string;
  color: string;
}

/**
 * Displays the admin dashboard overview, including platform statistics.
 */
@Component({
  selector: 'app-admin-overview',
  imports: [NgClass],
  templateUrl: './admin-overview.html',
  styleUrl: './admin-overview.scss',
})
export class AdminOverview {

  /**
   * Contains the platform statistics displayed in the KPI cards.
   * These are illustrative values and will later be replaced with API data.
   */
  readonly dashboardStats: DashboardStat[] = [
    {
      title: 'Total Restaurants',
      value: '128',
      description: 'Registered restaurants',
      icon: '🍽️',
      color: 'orange',
    },
    {
      title: 'Restaurant Owners',
      value: '96',
      description: 'Registered owners',
      icon: '👨‍🍳',
      color: 'purple',
    },
    {
      title: 'Total Orders',
      value: '2,450',
      description: 'Orders placed',
      icon: '📦',
      color: 'blue',
    },
    {
      title: 'Total Customers',
      value: '8,240',
      description: 'Registered customers',
      icon: '👥',
      color: 'green',
    },
  ];
}