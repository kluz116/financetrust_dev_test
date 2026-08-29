const express = require('express');
// Load and parse JSON file automatically
const jsonData = require('./data/data.json');

const app = express();
const PORT = process.env.PORT || 3000;

//const dataArray = JSON.parse(jsonData);

app.use(express.json());

let unique_recipe_count = {};
let count_per_recipe = [];
let busiest_postcode = {};
let match_by_name = [];
const hashmap = {};
let maxCount = 0;
let mostFrequentPostCode = null;


// 1. Count the number of each unique recipe names
app.get('/count1', (req, res) => {
    console.log("count " + jsonData);
    const unique_recipe_count_ = new Set(jsonData.map(recipe => recipe.recipe)).size;
    unique_recipe_count = {
        "unique_recipe_count": unique_recipe_count_
    }
    console.log("count " + unique_recipe_count_);
    addAttributeIfMissing("unique_recipe_count", unique_recipe_count_);
    res.status(200).json(unique_recipe_count);
});



// 2. Count the number of occurences for each uniquie recipe
app.get('/count2', (req, res) => {
    const counts = {};
    const counted = [];

    jsonData.forEach(item => {
        if (!counts[item.recipe]) {
            counts[item.recipe] = {
                "recipe": item.recipe,
                "count": 0,
            };
        }

        counts[item.recipe].count += 1;
    });
    console.log(counts);
    for (var i in counts)
        counted.push(counts[i]);

    console.log(counted);
    count_per_recipe = [{
        "count_per_recipe": counted
    }
    ];
    count_per_recipe = count_per_recipe[0];

    addAttributeIfMissing("count_per_recipe", counted);
    res.status(200).json(count_per_recipe);
});


//3. Find the postcode with most delivered recipes.
app.get('/count3', (req, res) => {

    for (const element of jsonData) {
        // Increment count or initialize to 1
        hashmap[element.postcode] = (hashmap[element.postcode] || 0) + 1;

        // Check if the current element has the highest frequency so far
        if (hashmap[element.postcode] > maxCount) {
            maxCount = hashmap[element.postcode];
            mostFrequentPostCode = element.postcode;
        }
    }
    busiest_postcode = {
        "busiest_postcode": {
            "postcode": mostFrequentPostCode,
            "delivery_count": maxCount
        }
    }
    addAttributeIfMissing("busiest_postcode", { "postcode": mostFrequentPostCode,
            "delivery_count": maxCount});
    res.status(200).json(busiest_postcode);
});


/* 4. List the recipe names (alphabetically ordered) that contain in their name one of the following words:
Potato
Veggie
Mushroom*/
app.get('/count4', (req, res) => {

    const items = ['Potato', 'Veggie', 'Mushroom'];
    const matchingRecipe = [];

    for (const searchValue of items) {
        const itemsSearched = jsonData.filter(element => element.recipe.includes(searchValue));
        console.log(JSON.stringify(itemsSearched));
        if (itemsSearched != null) {
            for (const item of itemsSearched) {
                matchingRecipe.push(item.recipe);
            }
        }
    }
    match_by_name = matchingRecipe.sort((a, b) => a.localeCompare(b));
    addAttributeIfMissing("match_by_name", match_by_name);
    res.status(200).json(match_by_name);

});



//generate Json file
const fs = require('fs').promises;

async function addAttributeIfMissing(attr, value) {
    const filePath = 'data/generated_data.json';
    const attribute = attr;
    const defaultValue = value;

    try {
        // 1. Read the file
        const data = await fs.readFile(filePath, 'utf8');
        console.log(data);
        const jsonObject = JSON.parse(data);

        // 2. Check if the attribute exists
        if (!Object.hasOwn(jsonObject, attribute)) {

            // 3. Add the attribute with its data
            jsonObject[attribute] = defaultValue;

            // 4. Write the updated object back to the file
            // JSON.stringify(..., null, 2) preserves readability with 2-space indentation
            await fs.writeFile(filePath, JSON.stringify(jsonObject, null, 2), 'utf8');
            console.log(`Added "${attribute}": "${defaultValue}" to ${filePath}`);
        } else {
            console.log(`Attribute "${attribute}" already exists. No changes made.`);
        }
    } catch (error) {
        console.error('Error processing the file:', error);
    }
}

addAttributeIfMissing();

app.listen(PORT, () => console.log(`listening on port ${PORT}`));