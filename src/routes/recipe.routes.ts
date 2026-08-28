import { Router } from "express";
import {
  uniqueRecipeCount,
  countPerRecipe,
  busiestPostcode,
  matchByName,
} from "../controllers/recipe.controller";

const router = Router();

/**
 * @openapi
 * /stats/unique-count:
 *   get:
 *     summary: Get the count of unique recipe names
 *     parameters:
 *       - in: query
 *         name: file
 *         schema:
 *           type: string
 *         description: Optional path to a custom fixtures JSON file
 *     responses:
 *       200:
 *         description: Unique recipe count
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 unique_recipe_count:
 *                   type: integer
 */
router.get("/unique-count", uniqueRecipeCount);

/**
 * @openapi
 * /stats/count-per-recipe:
 *   get:
 *     summary: Get occurrence count for each unique recipe, alphabetically sorted
 *     parameters:
 *       - in: query
 *         name: file
 *         schema:
 *           type: string
 *         description: Optional path to a custom fixtures JSON file
 *     responses:
 *       200:
 *         description: Count per recipe
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 count_per_recipe:
 *                   type: array
 *                   items:
 *                     type: object
 *                     properties:
 *                       recipe:
 *                         type: string
 *                       count:
 *                         type: integer
 */
router.get("/count-per-recipe", countPerRecipe);

/**
 * @openapi
 * /stats/busiest-postcode:
 *   get:
 *     summary: Get the postcode with the most delivered recipes
 *     parameters:
 *       - in: query
 *         name: file
 *         schema:
 *           type: string
 *         description: Optional path to a custom fixtures JSON file
 *     responses:
 *       200:
 *         description: Busiest postcode
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 busiest_postcode:
 *                   type: object
 *                   properties:
 *                     postcode:
 *                       type: string
 *                     delivery_count:
 *                       type: integer
 */
router.get("/busiest-postcode", busiestPostcode);

/**
 * @openapi
 * /stats/match-by-name:
 *   get:
 *     summary: List recipe names matching given keywords (default Potato, Veggie, Mushroom)
 *     parameters:
 *       - in: query
 *         name: words
 *         schema:
 *           type: string
 *         description: Comma-separated list of keywords to match against recipe names
 *       - in: query
 *         name: file
 *         schema:
 *           type: string
 *         description: Optional path to a custom fixtures JSON file
 *     responses:
 *       200:
 *         description: Matching recipe names
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 match_by_name:
 *                   type: array
 *                   items:
 *                     type: string
 */
router.get("/match-by-name", matchByName);

export default router;
