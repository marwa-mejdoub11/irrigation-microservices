export interface Parcelle {
  id: number;
  nom: string;
  superficie: number;
  seuilHumiditeMin: number;
  seuilHumiditeMax: number;
  debit: number;
  dureeMaxArrosage: number;
  delaiMinEntreArrosages: number;
}
//la forme d'une parcelle, comme la classe Java
export interface Mesure {
  id: number;
  capteurId: number;
  valeur: number;
  unite: string;
  dateMesure: string;
}

export interface ActionIrrigation {
  id: number;
  parcelleId: number;
  dateDebut: string;
  dateFin: string | null;
  duree: number;
  volumeEau: number;
  statut: 'EN_COURS' | 'TERMINEE' | 'INTERROMPUE';
  motif: string;
}

export interface AlerteStress {
  id: number;
  parcelleId: number;
  capteurId: number;
  humidite: number;
  dateAlerte: string;
  message: string;
}
export interface Capteur {
  id: number;
  type: 'HUMIDITE' | 'TEMPERATURE';
  localisation: string;
  etat: 'ACTIF' | 'INACTIF' | 'EN_PANNE';
  dateInstallation: string;
  parcelleId: number;
}