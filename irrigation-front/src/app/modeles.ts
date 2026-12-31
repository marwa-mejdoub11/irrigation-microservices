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