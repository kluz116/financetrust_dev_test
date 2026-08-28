import { describe, it, expect, vi, beforeEach } from "vitest";
import {
  getUniqueRecipeCount,
  getCountPerRecipe,
  getBusiestPostcode,
  getMatchByName,
  loadRecipes,
} from "../src/services/recipe.service";
import { Recipe } from "../src/types/recipe";

vi.mock("fs/promises", () => {
  const readFile = vi.fn();
  return {
    default: { readFile },
    readFile,
  };
});

import fs from "fs/promises";

const sampleRecipes: Recipe[] = [
  {
    postcode: "10001",
    recipe: "Mediterranean Baked Veggies",
    delivery: "Monday 9AM - 5PM",
  },
  {
    postcode: "10001",
    recipe: "Speedy Steak Fajitas",
    delivery: "Tuesday 9AM - 5PM",
  },
  {
    postcode: "10002",
    recipe: "Speedy Steak Fajitas",
    delivery: "Wednesday 9AM - 5PM",
  },
  {
    postcode: "10001",
    recipe: "Tex-Mex Tilapia",
    delivery: "Thursday 9AM - 5PM",
  },
  {
    postcode: "10003",
    recipe: "Mushroom Risotto",
    delivery: "Friday 9AM - 5PM",
  },
];

describe("getUniqueRecipeCount", () => {
  it("counts distinct recipe names", () => {
    expect(getUniqueRecipeCount(sampleRecipes)).toBe(4);
  });

  it("returns 0 for an empty list", () => {
    expect(getUniqueRecipeCount([])).toBe(0);
  });
});

describe("getCountPerRecipe", () => {
  it("counts occurrences per recipe, sorted alphabetically", () => {
    expect(getCountPerRecipe(sampleRecipes)).toEqual([
      { recipe: "Mediterranean Baked Veggies", count: 1 },
      { recipe: "Mushroom Risotto", count: 1 },
      { recipe: "Speedy Steak Fajitas", count: 2 },
      { recipe: "Tex-Mex Tilapia", count: 1 },
    ]);
  });

  it("returns an empty array for no recipes", () => {
    expect(getCountPerRecipe([])).toEqual([]);
  });
});

describe("getBusiestPostcode", () => {
  it("finds the postcode with the most deliveries", () => {
    expect(getBusiestPostcode(sampleRecipes)).toEqual({
      postcode: "10001",
      delivery_count: 3,
    });
  });

  it("returns a zeroed result for an empty list", () => {
    expect(getBusiestPostcode([])).toEqual({ postcode: "", delivery_count: 0 });
  });
});

describe("getMatchByName", () => {
  it("matches recipes containing default keywords (Potato, Veggie, Mushroom)", () => {
    expect(getMatchByName(sampleRecipes)).toEqual([
      "Mediterranean Baked Veggies",
      "Mushroom Risotto",
    ]);
  });

  it("matches recipes using custom keywords, case-insensitively", () => {
    expect(getMatchByName(sampleRecipes, ["steak", "TILAPIA"])).toEqual([
      "Speedy Steak Fajitas",
      "Tex-Mex Tilapia",
    ]);
  });

  it("returns an empty array when no recipe matches", () => {
    expect(getMatchByName(sampleRecipes, ["Zucchini"])).toEqual([]);
  });
});

describe("loadRecipes", () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it("parses JSON content from the given file path", async () => {
    (fs.readFile as any).mockResolvedValue(JSON.stringify(sampleRecipes));

    const result = await loadRecipes("./some/custom-fixture.json");
    expect(result).toEqual(sampleRecipes);
  });

  it("falls back to DATA_FILE env var when no path is given", async () => {
    process.env.DATA_FILE = "./data/data.json";
    (fs.readFile as any).mockResolvedValue(JSON.stringify(sampleRecipes));

    await loadRecipes();
    expect(fs.readFile).toHaveBeenCalledWith(
      expect.stringContaining("data.json"),
      "utf-8",
    );
  });
});
