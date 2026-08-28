export interface Recipe {
  postcode: string;
  recipe: string;
  delivery: string;
}

export interface CountPerRecipe {
  recipe: string;
  count: number;
}

export interface BusiestPostcode {
  postcode: string;
  delivery_count: number;
}

export interface StatsQueryOptions {
  file?: string;
  words?: string[];
}
