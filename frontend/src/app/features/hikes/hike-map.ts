import { AfterViewInit, Component, ElementRef, EventEmitter, Input, OnChanges, OnDestroy, Output, SimpleChanges, ViewChild } from '@angular/core';
import * as L from 'leaflet';

export interface MapPoint {
  latitude: number;
  longitude: number;
}

@Component({
  selector: 'app-hike-map',
  template: `
    <div #mapElement class="map" role="application" aria-label="Interactive trail map"></div>
    @if (routePoints.length < 2) {
      <p class="map-hint" role="status">Trail route geometry is unavailable.</p>
    }
    <ul class="legend" aria-label="Map legend">
      @if (routePoints.length > 1) {
        <li><span class="route-key" aria-hidden="true"></span>Trail route</li>
      }
      <li><span class="trailhead-key" aria-hidden="true"></span>Trailhead</li>
      @if (meetingPoint) {
        <li><span class="meeting-key" aria-hidden="true"></span>Hike meeting point</li>
      }
    </ul>
    <p class="map-hint">Route lines use NCC Open Data where available; other demo routes are schematic.</p>
    @if (meetingPointSelectable) {
      <p class="map-hint meeting-point-instruction">Click the map or drag the red marker to set the meeting point.</p>
    }
  `,
  styles: `
    :host { display: block; min-width: 0; }
    .map { width: 100%; height: 260px; min-height: 220px; border: 1px solid #d8e2da; border-radius: 0.4rem; z-index: 0; }
    .legend { display: flex; flex-wrap: wrap; gap: 0.5rem 1rem; margin: 0.55rem 0 0; padding: 0; list-style: none; color: #36493d; font-size: 0.8rem; }
    .legend li { display: inline-flex; align-items: center; gap: 0.4rem; }
    .route-key { width: 1.25rem; border-top: 3px solid #256b4a; }
    .trailhead-key, .meeting-key { width: 0.7rem; height: 0.7rem; border: 2px solid #fff; border-radius: 50%; box-shadow: 0 0 0 1px #344; }
    .trailhead-key { background: #256b4a; }
    .meeting-key { background: #b42318; }
    .map-hint { margin: 0.45rem 0 0; color: #536159; font-size: 0.85rem; }
    .meeting-point-instruction { margin-bottom: 0.75rem; }
  `,
})
export class HikeMapComponent implements AfterViewInit, OnChanges, OnDestroy {
  private routePointValues: MapPoint[] = [];
  @Input()
  set routePoints(value: MapPoint[] | null | undefined) {
    this.routePointValues = value ?? [];
    this.draw();
  }
  get routePoints(): MapPoint[] {
    return this.routePointValues;
  }
  @Input() trailhead: MapPoint | null = null;
  @Input() meetingPoint: MapPoint | null = null;
  @Input() meetingPointSelectable = false;
  @Output() readonly meetingPointChange = new EventEmitter<MapPoint>();
  @ViewChild('mapElement') private mapElement?: ElementRef<HTMLDivElement>;

  private map?: L.Map;
  private layers?: L.LayerGroup;
  private meetingMarker?: L.Marker;

  ngAfterViewInit(): void {
    const element = this.mapElement?.nativeElement;
    if (!element) return;
    this.map = L.map(element, { scrollWheelZoom: false, zoomControl: true });
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      maxZoom: 19,
      attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors',
    }).addTo(this.map);
    this.layers = L.layerGroup().addTo(this.map);
    this.map.on('click', (event: L.LeafletMouseEvent) => {
      if (this.meetingPointSelectable) {
        this.setMeetingPoint({ latitude: event.latlng.lat, longitude: event.latlng.lng }, true);
      }
    });
    this.draw();
  }

  ngOnChanges(_changes: SimpleChanges): void {
    this.draw();
  }

  ngOnDestroy(): void {
    this.map?.remove();
  }

  private draw(): void {
    if (!this.map || !this.layers) return;
    this.layers.clearLayers();
    this.meetingMarker = undefined;

    const route = this.routePoints.map(({ latitude, longitude }) => L.latLng(latitude, longitude));
    if (route.length > 1) {
      L.polyline(route, { color: '#256b4a', weight: 5, opacity: 0.9 }).addTo(this.layers);
    }

    const trailhead = this.trailhead ?? this.routePoints[0] ?? this.meetingPoint;
    if (trailhead) {
      L.circleMarker([trailhead.latitude, trailhead.longitude], {
        radius: 7,
        color: '#fff',
        weight: 2,
        fillColor: '#256b4a',
        fillOpacity: 1,
      }).bindTooltip('Trailhead').addTo(this.layers);
    }

    if (this.meetingPoint) {
      const markerIcon = L.divIcon({
        className: 'meeting-point-marker',
        html: '<span aria-hidden="true"></span>',
        iconSize: [24, 32],
        iconAnchor: [12, 30],
      });
      this.meetingMarker = L.marker(
        [this.meetingPoint.latitude, this.meetingPoint.longitude],
        {
          icon: markerIcon,
          draggable: this.meetingPointSelectable,
          keyboard: true,
          title: 'Hike meeting point',
        },
      ).bindTooltip('Hike meeting point').addTo(this.layers);
      if (this.meetingPointSelectable) {
        this.meetingMarker.on('click', () => {
          this.meetingMarker?.openTooltip();
        });
      }
      this.meetingMarker.on('dragend', () => {
        const point = this.meetingMarker?.getLatLng();
        if (point) this.meetingPointChange.emit({ latitude: point.lat, longitude: point.lng });
      });
    }

    const bounds = L.latLngBounds([
      ...route,
      ...(this.meetingPoint ? [L.latLng(this.meetingPoint.latitude, this.meetingPoint.longitude)] : []),
    ]);
    if (bounds.isValid()) this.map.fitBounds(bounds.pad(0.18), { maxZoom: 15 });
    else this.map.setView([45.42, -75.7], 11);
  }

  private setMeetingPoint(point: MapPoint, emit: boolean): void {
    if (!this.meetingPointSelectable || !this.meetingMarker) return;
    this.meetingMarker.setLatLng([point.latitude, point.longitude]);
    if (emit) this.meetingPointChange.emit(point);
  }
}
