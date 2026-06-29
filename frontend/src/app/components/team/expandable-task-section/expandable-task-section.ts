import {Component, Input, OnInit, OnDestroy} from '@angular/core';
import {NgIf} from '@angular/common';

@Component({
  selector: 'app-expandable-task-section',
  imports: [NgIf],
  templateUrl: './expandable-task-section.html',
  styleUrl: './expandable-task-section.css',
})
export class ExpandableTaskSection implements OnInit, OnDestroy {
  @Input() sectionName!: string;
  @Input() repoId = 0;
  expanded = false;
  private static lastExpanded = new Map<number, Map<string, boolean>>();

  ngOnInit() {
    this.expanded = ExpandableTaskSection.lastExpanded.get(this.repoId)?.get(this.sectionName) ?? false;
  }

  ngOnDestroy() {
    if (!ExpandableTaskSection.lastExpanded.has(this.repoId)) {
      ExpandableTaskSection.lastExpanded.set(this.repoId, new Map());
    }
    ExpandableTaskSection.lastExpanded.get(this.repoId)!.set(this.sectionName, this.expanded);
  }


}
