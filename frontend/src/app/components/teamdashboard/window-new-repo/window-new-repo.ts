import {Component, EventEmitter, inject, Input, Output,ChangeDetectorRef} from '@angular/core';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {NgIf} from '@angular/common';
import {ToastrService} from 'ngx-toastr';
import {TeamService} from '../../../services/team.service';
import {PopupAreYouSure} from '../popup-are-you-sure/popup-are-you-sure';

@Component({
  selector: 'app-window-new-repo',
  imports: [
    ReactiveFormsModule,
    FormsModule,
    NgIf,
    PopupAreYouSure
  ],
  templateUrl: './window-new-repo.html',
  styleUrl: './window-new-repo.css',
})
export class WindowNewRepo {
  @Input() teamId!: number;
  @Output() created = new EventEmitter<string>();
  newRepo={name:'',URL:''};
  teamService=inject(TeamService);
  toastr=inject(ToastrService);
  showPopup=false;
  cdr=inject(ChangeDetectorRef);

  get isValidRepoUrl(): boolean {
    return this.newRepo.URL.includes('.');
  }

  get confirmMessage(): string {
    return `Sei sicuro di voler creare il progetto "${this.newRepo.name}"?`;
  }

  creaRepo(){
    const createdUrl = this.newRepo.URL;
    this.teamService.addRepository(this.teamId,this.newRepo?.name,this.newRepo?.URL).subscribe({
      next: () => {
        this.toastr.success(`Progetto "${this.newRepo.name}" creato con successo`);
        this.newRepo={name:'',URL:''};
        this.created.emit(createdUrl);
        this.cdr.detectChanges();
      }
    });
  }
}
