import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { FeedbackToastComponent } from './shared/components/feedback-toast/feedback-toast.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, FeedbackToastComponent],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {}
