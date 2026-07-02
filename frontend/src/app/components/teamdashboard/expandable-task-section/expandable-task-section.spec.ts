import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ExpandableTaskSection } from './expandable-task-section';

describe('ExpandableTaskSection', () => {
  let component: ExpandableTaskSection;
  let fixture: ComponentFixture<ExpandableTaskSection>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ExpandableTaskSection],
    }).compileComponents();

    fixture = TestBed.createComponent(ExpandableTaskSection);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
