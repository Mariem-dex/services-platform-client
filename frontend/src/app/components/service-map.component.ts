import { AfterViewInit, Component, ElementRef, Input, OnChanges, OnDestroy, SimpleChanges, ViewChild } from '@angular/core';
import * as L from 'leaflet';
import { ServiceCard } from '../core/models';

@Component({
  selector: 'app-service-map',
  standalone: true,
  template: '<div #mapElement class="map-frame" role="img" aria-label="Map of service providers"></div>',
  styles: [`
    .map-frame { border-radius: 1rem; height: 100%; min-height: 19rem; overflow: hidden; }
  `]
})
export class ServiceMapComponent implements AfterViewInit, OnChanges, OnDestroy {
  @Input() services: ServiceCard[] = [];
  @ViewChild('mapElement') private mapElement?: ElementRef<HTMLElement>;

  private map: L.Map | null = null;
  private markerLayer: L.LayerGroup | null = null;

  ngAfterViewInit(): void {
    if (!this.mapElement) return;
    this.map = L.map(this.mapElement.nativeElement, { scrollWheelZoom: false }).setView([36.8065, 10.1815], 11);
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      maxZoom: 19,
      attribution: '&copy; OpenStreetMap contributors'
    }).addTo(this.map);
    this.markerLayer = L.layerGroup().addTo(this.map);
    this.updateMarkers();
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['services']) this.updateMarkers();
  }

  ngOnDestroy(): void {
    this.map?.remove();
    this.map = null;
  }

  private updateMarkers(): void {
    if (!this.map || !this.markerLayer) return;
    this.markerLayer.clearLayers();
    const points: L.LatLngExpression[] = [];
    for (const service of this.services) {
      if (service.latitude === null || service.longitude === null) continue;
      const position: L.LatLngExpression = [service.latitude, service.longitude];
      points.push(position);
      L.circleMarker(position, {
        radius: 8,
        color: '#185f3e',
        fillColor: '#67c38f',
        fillOpacity: 0.9,
        weight: 2
      }).bindPopup(`<strong>${this.escapeHtml(service.title)}</strong><br>${this.escapeHtml(service.zone)}`)
        .addTo(this.markerLayer);
    }
    if (points.length > 1) this.map.fitBounds(L.latLngBounds(points), { padding: [24, 24] });
    else if (points.length === 1) this.map.setView(points[0], 13);
    else this.map.setView([36.8065, 10.1815], 11);
  }

  private escapeHtml(value: string): string {
    const element = document.createElement('span');
    element.textContent = value;
    return element.innerHTML;
  }
}
