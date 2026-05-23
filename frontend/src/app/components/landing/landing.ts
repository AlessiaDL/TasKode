import { Component, inject, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import Keycloak from 'keycloak-js';

@Component({
  selector: 'app-landing',
  imports: [CommonModule],
  templateUrl: './landing.html',
  styleUrl: './landing.css'
})
export class Landing implements OnInit {
  private keycloak = inject(Keycloak);
  private cdr = inject(ChangeDetectorRef);

  terminalLines = [
    'Inizializzazione TasKode...',
    'Caricamento workspace...',
    'Pronto.'
  ];

  displayedTerminal: string[] = [];
  showLogin = false;
  showCursor = true;
  currentLine = 0;
  currentChar = 0;

  ngOnInit() {
    setInterval(() => {
      this.showCursor = !this.showCursor;
      this.cdr.detectChanges();
    }, 500);

    setTimeout(() => this.typeNext(), 2000);
  }

  typeNext() {
    if (this.currentLine >= this.terminalLines.length) {
      this.showLogin = true;
      this.cdr.detectChanges();
      return;
    }

    if (this.currentChar === 0) {
      this.displayedTerminal = [...this.displayedTerminal, ''];
    }

    const line = this.terminalLines[this.currentLine];

    if (this.currentChar < line.length) {
      const updated = [...this.displayedTerminal];
      updated[this.currentLine] = updated[this.currentLine] + line[this.currentChar];
      this.displayedTerminal = updated;
      this.currentChar++;
      this.cdr.detectChanges();
      setTimeout(() => this.typeNext(), 30);
    } else {
      this.currentLine++;
      this.currentChar = 0;
      this.cdr.detectChanges();
      setTimeout(() => this.typeNext(), 300);
    }
  }

  login() {
    this.keycloak.login({ redirectUri: window.location.origin + '/dashboard' });
  }
}
