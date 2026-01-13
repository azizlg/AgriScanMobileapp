package com.agriscan.app.data.crops

import android.content.Context
import kotlinx.serialization.json.Json
import java.io.IOException

/**
 * Repository for accessing crop knowledge data
 * Provides search, filter, and detailed crop information
 */
class CropLibraryRepository(private val context: Context) {
    
    private val json = Json { 
        ignoreUnknownKeys = true
        prettyPrint = true
    }
    
    /**
     * Get all crops
     */
    fun getAllCrops(): List<CropKnowledge> {
        return listOf(
            getAppleData(),
            getCitrusData(),
            getCornData(),
            getGrapesData(),
            getOliveData(),
            getDatePalmData(),
            getPotatoData(),
            getTomatoData(),
            getWatermelonData()
        )
    }
    
    /**
     * Get crop by ID
     */
    fun getCropById(cropId: String): CropKnowledge? {
        return getAllCrops().firstOrNull { it.cropId == cropId }
    }
    
    /**
     * Search crops by name
     */
    fun searchCrops(query: String): List<CropKnowledge> {
        if (query.isBlank()) return getAllCrops()
        
        val lowerQuery = query.lowercase()
        return getAllCrops().filter {
            it.commonName.lowercase().contains(lowerQuery) ||
            it.scientificName.lowercase().contains(lowerQuery) ||
            it.arabicName.contains(query)
        }
    }
    
    /**
     * Filter crops by category
     */
    fun filterByCategory(category: CropCategory): List<CropKnowledge> {
        return getAllCrops().filter { it.category == category.name }
    }
    
    /**
     * Get nutrient constants for integration with Fertility Calculator
     */
    fun getNutrientConstants(cropId: String): Triple<Double, Double, Double>? {
        val crop = getCropById(cropId) ?: return null
        return Triple(
            crop.nutrientBenchmarks.nRemovalPerTon,
            crop.nutrientBenchmarks.pRemovalPerTon,
            crop.nutrientBenchmarks.kRemovalPerTon
        )
    }
    
    /**
     * Get financial constants for integration with Profitability Calculator
     */
    fun getFinancialConstants(cropId: String): Pair<Double, Double>? {
        val crop = getCropById(cropId) ?: return null
        return Pair(
            crop.financialBenchmarks.averageYieldPerHa,
            crop.financialBenchmarks.averageCostPerHa
        )
    }
    
    // Crop data methods follow...
    
    private fun getAppleData() = CropKnowledge(
        cropId = "apple",
        commonName = "Apple",
        scientificName = "Malus domestica",
        arabicName = "تفاح",
        emoji = "🍎",
        category = CropCategory.TREE.name,
        shortDescription = "Deciduous fruit tree producing crisp, sweet fruits. Requires cold winters for proper flowering.",
        images = listOf(
            "https://images.unsplash.com/photo-1568702846914-96b305d2aaeb",
            "https://images.unsplash.com/photo-1570913149827-d2ac84ab3f9a"
        ),
        
        botanicalRequirements = BotanicalRequirements(
            temperature = TemperatureRequirement(
                optimalMin = 15.0,
                optimalMax = 25.0,
                absoluteMin = -30.0,
                absoluteMax = 35.0
            ),
            soilPH = SoilPHRequirement(min = 5.5, max = 7.0, optimal = 6.0),
            soilTypes = listOf("Loamy", "Sandy loam", "Well-drained clay"),
            altitudeRange = Pair(500, 2500),
            sunlightHours = 6
        ),
        
        cultivationTimeline = CultivationTimeline(
            plantingMonthsStart = "November",
            plantingMonthsEnd = "March",
            harvestMonthsStart = "August",
            harvestMonthsEnd = "November",
            totalCycleDays =  365,
            growthStages = listOf(
                GrowthStage(
                    name = "Dormancy",
                    duration = "3-4 months",
                    keyActivities = listOf("Pruning", "Winter protection", "Soil preparation"),
                    criticalFactors = listOf("Chill hours accumulation", "Pest management")
                ),
                GrowthStage(
                    name = "Bud Break & Flowering",
                    duration = "3-4 weeks",
                    keyActivities = listOf("Pollination support", "Frost protection", "Irrigation"),
                    criticalFactors = listOf("Temperature", "Pollinator activity", "Frost risk")
                ),
                GrowthStage(
                    name = "Fruit Development",
                    duration = "120-150 days",
                    keyActivities = listOf("Thinning", "Irrigation", "Fertilization", "Pest control"),
                    criticalFactors = listOf("Water availability", "Nutrient balance", "Disease pressure")
                ),
                GrowthStage(
                    name = "Maturation",
                    duration = "30-40 days",
                    keyActivities = listOf("Monitor ripening", "Reduce irrigation", "Pre-harvest treatment"),
                    criticalFactors = listOf("Sugar accumulation", "Color development", "Firmness")
                )
            )
        ),
        
        nutrientBenchmarks = NutrientBenchmarks(
            nRemovalPerTon = 4.5,
            pRemovalPerTon = 1.8,
            kRemovalPerTon = 5.2,
            recommendedNPKRatio = "10-10-10",
            organicAmendments = listOf("Compost", "Well-rotted manure", "Green manure"),
            micronutrients = listOf("Zinc", "Boron", "Iron", "Manganese"),
            fertilizerSchedule = listOf(
                FertilizationStage(
                    stage = "Pre-bloom",
                    timing = "Early spring",
                    npkAmount = "30% of annual N",
                    notes = "Apply before bud break"
                ),
                FertilizationStage(
                    stage = "Post-bloom",
                    timing = "After fruit set",
                    npkAmount = "40% of annual N",
                    notes = "Split into 2-3 applications"
                ),
                FertilizationStage(
                    stage = "Post-harvest",
                    timing = "After picking",
                    npkAmount = "30% of annual N",
                    notes = "Focus on K for winter hardiness"
                )
            )
        ),
        
        waterNeeds = WaterNeeds(
            annualRequirement = 6000,
            peakDailyRequirement = 45.0,
            droughtSensitivity = DroughtSensitivity.MODERATE.name,
            criticalStages = listOf("Flowering", "Fruit development", "Pre-harvest"),
            irrigationMethods = listOf("Drip irrigation", "Micro-sprinklers", "Flood irrigation"),
            waterEfficiency = "High with drip systems"
        ),
        
        commonVarieties = listOf(
            "Golden Delicious",
            "Gala",
            "Fuji",
            "Granny Smith",
            "Red Delicious",
            "Honeycrisp"
        ),
        
        pestsAndDiseases = listOf(
            PestDisease(
                name = "Apple Scab",
                type = "Disease",
                severity = "High",
                symptoms = "Dark, scabby lesions on leaves and fruits",
                management = listOf(
                    "Plant resistant varieties",
                    "Remove fallen leaves",
                    "Apply fungicides during wet periods",
                    "Maintain good air circulation"
                )
            ),
            PestDisease(
                name = "Codling Moth",
                type = "Pest",
                severity = "High",
                symptoms = "Worm holes in fruits, frass at entry points",
                management = listOf(
                    "Pheromone traps for monitoring",
                    "Timely insecticide applications",
                    "Remove dropped fruits",
                    "Use mating disruption"
                )
            ),
            PestDisease(
                name = "Fire Blight",
                type = "Disease",
                severity = "Moderate",
                symptoms = "Blackened, burnt-looking shoots and blossoms",
                management = listOf(
                    "Prune infected branches",
                    "Apply copper sprays",
                    "Avoid excessive nitrogen",
                    "Plant resistant varieties"
                )
            )
        ),
        
        financialBenchmarks = FinancialBenchmarks(
            averageYieldPerHa = 25.0,
            yieldRange = Pair(15.0, 40.0),
            averageCostPerHa = 45000.0,
            laborDaysPerHa = 120,
            priceVolatility = PriceVolatility.MODERATE.name,
            marketDemand = "High",
            exportPotential = true
        ),
        
        resources = listOf(
            ExternalResource(
                title = "Apple Production Guide",
                type = "PDF",
                url = "https://extension.psu.edu/apples",
                source = "Penn State Extension"
            ),
            ExternalResource(
                title = "Integrated Pest Management for Apples",
                type = "Article",
                url = "https://ipm.ucanr.edu/PMG/PESTNOTES/pn7412.html",
                source = "UC IPM"
            )
        ),
        
        bestPractices = listOf(
            "Ensure adequate chill hours (700-1000) for proper flowering",
            "Thin fruits to 1 per cluster for better size and quality",
            "Maintain tree height at 2.5-3m for easier management",
            "Apply dormant oil spray to control overwintering pests",
            "Use mulch to conserve moisture and suppress weeds"
        ),
        
        commonMistakes = listOf(
            "Over-fertilizing with nitrogen leading to excessive vegetative growth",
            "Planting in poorly drained soils",
            "Ignoring pollination requirements",
            "Harvesting too early before full maturity",
            "Neglecting winter pruning"
        ),
        
        harvestingTips = listOf(
            "Test firmness and sugar content before harvest",
            "Pick when background color changes from green to yellow",
            "Harvest in cool morning hours",
            "Handle carefully to avoid bruising",
           " Separate different varieties during storage"
        ),
        
        storageGuidelines = "Store at 0-4°C with 90-95% relative humidity. Controlled atmosphere storage (CA) can extend shelf life to 10-12 months.",
        
        certificationOptions = listOf("GlobalGAP", "Organic", "Rainforest Alliance", "Fair Trade")
    )
    
    // Additional crop data methods will be created similarly...
    // For brevity, I'll create a few more complete examples
    
    private fun getCitrusData() = CropKnowledge(
        cropId = "citrus",
        commonName = "Citrus",
        scientificName = "Citrus spp.",
        arabicName = "حمضيات",
        emoji = "🍊",
        category = CropCategory.TREE.name,
        shortDescription = "Evergreen fruit trees including oranges, lemons, and limes. Thrive in subtropical climates.",
        images = listOf(
            "https://images.unsplash.com/photo-1582979512210-99b6a53386f9",
            "https://images.unsplash.com/photo-1547514701-42782101795e"
        ),
        
        botanicalRequirements = BotanicalRequirements(
            temperature = TemperatureRequirement(
                optimalMin = 13.0,
                optimalMax = 28.0,
                absoluteMin = -2.0,
                absoluteMax = 40.0
            ),
            soilPH = SoilPHRequirement(min = 5.5, max = 7.5, optimal = 6.0),
            soilTypes = listOf("Sandy loam", "Loamy", "Well-drained alluvial"),
            altitudeRange = Pair(0, 1000),
            sunlightHours = 8
        ),
        
        cultivationTimeline = CultivationTimeline(
            plantingMonthsStart = "February",
            plantingMonthsEnd = "April",
            harvestMonthsStart = "November",
            harvestMonthsEnd = "May",
            totalCycleDays = 365,
            growthStages = listOf(
                GrowthStage(
                    name = "Vegetative Growth",
                    duration = "90-120 days",
                    keyActivities = listOf("Irrigation", "Weed control", "Training"),
                    criticalFactors = listOf("Water availability", "Nutrient supply")
                ),
                GrowthStage(
                    name = "Flowering",
                    duration = "30-45 days",
                    keyActivities = listOf("Bee management", "Irrigation", "Pest control"),
                    criticalFactors = listOf("Pollination", "Temperature", "Water stress")
                ),
                GrowthStage(
                    name = "Fruit Development",
                    duration = "180-240 days",
                    keyActivities = listOf("Fertilization", "Irrigation", "Pest/disease management"),
                    criticalFactors = listOf("Water balance", "Calcium supply", "Disease pressure")
                ),
                GrowthStage(
                    name = "Maturation",
                    duration = "60-90 days",
                    keyActivities = listOf("Monitor TSS", "Reduce nitrogen", "Pre-harvest sprays"),
                    criticalFactors = listOf("Sugar:acid ratio", "Color development")
                )
            )
        ),
        
        nutrientBenchmarks = NutrientBenchmarks(
            nRemovalPerTon = 5.0,
            pRemovalPerTon = 1.5,
            kRemovalPerTon = 6.0,
            recommendedNPKRatio = "12-6-12",
            organicAmendments = listOf("Compost", "Farmyard manure", "Vermicompost"),
            micronutrients = listOf("Zinc", "Manganese", "Iron", "Boron"),
            fertilizerSchedule = listOf(
                FertilizationStage(
                    stage = "Pre-bloom",
                    timing = "January-February",
                    npkAmount = "25% of annual N",
                    notes = "Focus on nitrogen for vegetative growth"
                ),
                FertilizationStage(
                    stage = "Fruit set",
                    timing = "April-May",
                    npkAmount = "30% of annual N",
                    notes = "Increase potassium for fruit development"
                ),
                FertilizationStage(
                    stage = "Fruit development",
                    timing = "June-August",
                    npkAmount = "30% of annual N",
                    notes = "Balanced NPK + micronutrients"
                ),
                FertilizationStage(
                    stage = "Post-harvest",
                    timing = "September-October",
                    npkAmount = "15% of annual N",
                    notes = "Maintain tree health"
                )
            )
        ),
        
        waterNeeds = WaterNeeds(
            annualRequirement = 7000,
            peakDailyRequirement = 50.0,
            droughtSensitivity = DroughtSensitivity.HIGH.name,
            criticalStages = listOf("Flowering", "Fruit set", "Fruit enlargement"),
            irrigationMethods = listOf("Drip irrigation", "Micro-sprinklers"),
            waterEfficiency = "Very high with drip irrigation"
        ),
        
        commonVarieties = listOf(
            "Navel Orange",
            "Valencia Orange",
            "Clementine",
            "Meyer Lemon",
            "Eureka Lemon",
            "Persian Lime"
        ),
        
        pestsAndDiseases = listOf(
            PestDisease(
                name = "Citrus Greening (HLB)",
                type = "Disease",
                severity = "High",
                symptoms = "Yellowing leaves, lopsided fruits, bitter taste",
                management = listOf(
                    "Control psyllid vectors",
                    "Remove infected trees",
                    "Use disease-free nursery stock",
                    "Apply nutritional sprays"
                )
            ),
            PestDisease(
                name = "Citrus Canker",
                type = "Disease",
                severity = "High",
                symptoms = "Raised lesions on leaves, fruits, and twigs",
                management = listOf(
                    "Copper sprays",
                    "Windbreaks",
                    "Remove infected material",
                    "Quarantine procedures"
                )
            ),
            PestDisease(
                name = "Scale Insects",
                type = "Pest",
                severity = "Moderate",
                symptoms = "Honeydew, sooty mold, weakened trees",
                management = listOf(
                    "Beneficial insects",
                    "Horticultural oil sprays",
                    "Prune heavily infested branches"
                )
            )
        ),
        
        financialBenchmarks = FinancialBenchmarks(
            averageYieldPerHa = 30.0,
            yieldRange = Pair(20.0, 50.0),
            averageCostPerHa = 55000.0,
            laborDaysPerHa = 140,
            priceVolatility = PriceVolatility.MODERATE.name,
            marketDemand = "Very High",
            exportPotential = true
        ),
        
        resources = listOf(
            ExternalResource(
                title = "Citrus Production Guide",
                type = "PDF",
                url = "https://edis.ifas.ufl.edu/topic_citrus_production",
                source = "University of Florida IFAS"
            ),
            ExternalResource(
                title = "Citrus Pest Management Guidelines",
                type = "Article",
                url = "https://ipm.ucanr.edu/PMG/PESTNOTES/pn74116.html",
                source = "UC IPM"
            )
        ),
        
        bestPractices = listOf(
            "Plant on raised beds or ridges for better drainage",
            "Use certified disease-free budwood/seedlings",
            "Maintain proper tree spacing (5x5m to 6x6m)",
            "Apply mulch around trees but keep away from trunk",
            "Scout regularly for pests and diseases"
        ),
        
        commonMistakes = listOf(
            "Overwatering leading to root rot",
            "Planting in waterlogged areas",
            "Using infected planting material",
            "Inadequate pest and disease monitoring",
            "Harvesting immature fruits"
        ),
        
        harvestingTips = listOf(
            "Check TSS (Total Soluble Solids) - should be 10-12°Brix minimum",
            "Harvest when color breaks (40-60% colored)",
            "Use clippers, don't pull fruits",
            "Handle carefully to avoid skin damage",
            "Sort by size and quality immediately"
        ),
        
        storageGuidelines = "Store at 3-8°C depending on variety. Relative humidity 85-90%. Oranges can be stored for 8-12 weeks.",
        
        certificationOptions = listOf("GlobalGAP", "Organic", "USDA", "Rainforest Alliance")
    )
    
    // Placeholder methods for remaining crops - will contain similar detailed data
    private fun getCornData() = CropKnowledge(
        cropId = "corn",
        commonName = "Corn (Maize)",
        scientificName = "Zea mays",
        arabicName = "ذرة",
        emoji = "🌽",
        category = CropCategory.FIELD_CROP.name,
        shortDescription = "Staple cereal grain cultivated globally. High-yielding warm-season crop essential for food, feed, and industrial uses.",
        images = listOf(
            "https://images.unsplash.com/photo-1551754655-cd27e38d2076",
            "https://images.unsplash.com/photo-1603042880207-9d61f9a59c60"
        ),
        
        botanicalRequirements = BotanicalRequirements(
            temperature = TemperatureRequirement(
                optimalMin = 18.0,
                optimalMax = 27.0,
                absoluteMin = 10.0,
                absoluteMax = 35.0
            ),
            soilPH = SoilPHRequirement(min = 5.5, max = 7.0, optimal = 6.5),
            soilTypes = listOf("Well-drained loam", "Sandy loam", "Clay loam with good drainage"),
            altitudeRange = Pair(0, 4000),
            sunlightHours = 8
        ),
        
        cultivationTimeline = CultivationTimeline(
            plantingMonthsStart = "April",
            plantingMonthsEnd = "June",
            harvestMonthsStart = "August",
            harvestMonthsEnd = "November",
            totalCycleDays = 110,
            growthStages = listOf(
                GrowthStage(
                    name = "Germination & Emergence",
                    duration = "7-14 days",
                    keyActivities = listOf("Ensure soil moisture", "Monitor temperature", "Weed control"),
                    criticalFactors = listOf("Soil temp >10°C", "Adequate moisture for germination")
                ),
                GrowthStage(
                    name = "Vegetative Growth",
                    duration = "30-40 days",
                    keyActivities = listOf("First nitrogen application", "Irrigation", "Pest scouting"),
                    criticalFactors = listOf("Nitrogen availability", "Water stress prevention")
                ),
                GrowthStage(
                    name = "Tasseling & Silking",
                    duration = "10-14 days",
                    keyActivities = listOf("Critical irrigation", "Pollination support", "Nutrient boost"),
                    criticalFactors = listOf("Peak water demand", "Prevent water stress", "Adequate nutrition")
                ),
                GrowthStage(
                    name = "Grain Filling",
                    duration = "40-50 days",
                    keyActivities = listOf("Maintain irrigation", "Monitor for diseases", "Pest management"),
                    criticalFactors = listOf("Consistent moisture", "Disease prevention")
                ),
                GrowthStage(
                    name = "Maturation",
                    duration = "14-21 days",
                    keyActivities = listOf("Reduce irrigation", "Monitor moisture content", "Harvest prep"),
                    criticalFactors = listOf("Grain moisture 20-25%", "Prevent lodging")
                )
            )
        ),
        
        nutrientBenchmarks = NutrientBenchmarks(
            nRemovalPerTon = 18.0,
            pRemovalPerTon = 4.0,
            kRemovalPerTon = 6.5,
            recommendedNPKRatio = "135:62:50 kg/ha",
            organicAmendments = listOf("FYM 4-5 t/acre", "Compost", "Green manure"),
            micronutrients = listOf("Zinc", "Sulfur", "Boron"),
            fertilizerSchedule = listOf(
                FertilizationStage(
                    stage = "Basal application",
                    timing = "At planting",
                    npkAmount = "Full P and K, 1/3 N",
                    notes = "Mix fertilizer with soil at 5cm depth"
                ),
                FertilizationStage(
                    stage = "First topdressing",
                    timing = "25-30 days after planting (knee-high)",
                    npkAmount = "1/3 of total nitrogen",
                    notes = "Side-dress or broadcast before irrigation"
                ),
                FertilizationStage(
                    stage = "Second topdressing",
                    timing = "45-50 days (tasseling)",
                    npkAmount = "Remaining 1/3 nitrogen",
                    notes = "Critical for grain development"
                ),
                FertilizationStage(
                    stage = "Foliar nutrition",
                    timing = "Optional at silking",
                    npkAmount = "Micronutrient spray (Zn, B)",
                    notes = "Address deficiencies if observed"
                )
            )
        ),
        
        waterNeeds = WaterNeeds(
            annualRequirement = 6500,
            peakDailyRequirement = 75.0,
            droughtSensitivity = DroughtSensitivity.HIGH.name,
            criticalStages = listOf("Tasseling", "Silking", "Grain filling"),
            irrigationMethods = listOf("Drip irrigation", "Sprinkler", "Furrow irrigation"),
            waterEfficiency = "Moderate to high with proper management"
        ),
        
        commonVarieties = listOf(
            "Dent Corn (Field)",
            "Sweet Corn (Silver Queen, Peaches & Cream)",
            "Popcorn (Strawberry)",
            "Flint Corn (Indian)",
            "Hybrid DMRH301",
            "Hybrid DMRH308",
            "Golden Bantam",
            "Ambrosia"
        ),
        
        pestsAndDiseases = listOf(
            PestDisease(
                name = "Fall Armyworm",
                type = "Pest",
                severity = "High",
                symptoms = "Windowpane damage on leaves, feeding on cobs, rapid defoliation",
                management = listOf(
                    "Scout fields regularly",
                    "Apply Bt or chemical insecticides",
                    "Use pheromone traps",
                    "Plant early to avoid peak populations"
                )
            ),
            PestDisease(
                name = "Corn Earworm",
                type = "Pest",
                severity = "Moderate",
                symptoms = "Larvae feeding on kernels, entry holes in ear tips",
                management = listOf(
                    "Apply mineral oil to silk",
                    "Use Bt applications",
                    "Plant resistant varieties",
                    "Time planting to avoid peak flights"
                )
            ),
            PestDisease(
                name = "Gray Leaf Spot",
                type = "Disease",
                severity = "High",
                symptoms = "Rectangular gray-brown lesions on leaves, premature drying",
                management = listOf(
                    "Use resistant hybrids",
                    "Rotate crops",
                    "Remove crop residue",
                    "Apply fungicides if severe"
                )
            ),
            PestDisease(
                name = "Northern Corn Leaf Blight",
                type = "Disease",
                severity = "Moderate",
                symptoms = "Large spindle-shaped lesions, tan to gray color",
                management = listOf(
                    "Plant resistant varieties",
                    "Crop rotation",
                    "Fungicide application at first sign",
                   "Maintain field sanitation"
                )
            ),
            PestDisease(
                name = "Corn Smut",
                type = "Disease",
                severity = "Moderate",
                symptoms = "Large galls on ears, tassels, and stalks filled with black spores",
                management = listOf(
                    "Remove and destroy galls before they break",
                    "Avoid excessive nitrogen",
                    "Use resistant hybrids",
                    "Prevent mechanical injury"
                )
            )
        ),
        
        financialBenchmarks = FinancialBenchmarks(
            averageYieldPerHa = 8.5,
            yieldRange = Pair(5.0, 12.0),
            averageCostPerHa = 45000.0,
            laborDaysPerHa = 60,
            priceVolatility = PriceVolatility.MODERATE.name,
            marketDemand = "Very High",
            exportPotential = true
        ),
        
        resources = listOf(
            ExternalResource(
                title = "Corn Production Guide",
                type = "PDF",
                url = "https://www.fao.org/3/i7009e/i7009e.pdf",
                source = "FAO"
            ),
            ExternalResource(
                title = "Integrated Pest Management in Corn",
                type = "Article",
                url = "https://ipm.ucanr.edu/PMG/selectnewpest.corn.html",
                source = "UC IPM"
            ),
            ExternalResource(
                title = "Corn Fertilizer Management",
                type = "PDF",
                url = "https://extension.umn.edu/crop-specific-needs/fertilizing-corn",
                source = "University of Minnesota Extension"
            )
        ),
        
        bestPractices = listOf(
            "Plant when soil temperature reaches 10-12°C for uniform germination",
            "Maintain proper plant population (60,000-70,000 plants/ha)",
            "Apply nitrogen in split doses for efficiency",
            "Irrigate deeply during critical reproductive stages",
            "Scout fields weekly for pests and diseases"
        ),
        
        commonMistakes = listOf(
            "Planting in cold, wet soil leading to poor germination",
            "Excessive plant density causing lodging",
            "Applying all nitrogen at once, leading to leaching",
            "Water stress during tasseling and silking",
            "Delayed harvest causing field losses"
        ),
        
        harvestingTips = listOf(
            "Harvest when grain moisture is 20-25%",
            "Check black layer formation at kernel base",
            "Use combine harvester for large fields",
            "Dry grain to 13-14% moisture for safe storage",
            "Store in clean, ventilated bins"
        ),
        
        storageGuidelines = "Dry corn to 13-14% moisture content before storage. Store in cool, dry, well-ventilated bins. Monitor for pest activity and temperature. Properly stored corn can last 1-2 years.",
        
        certificationOptions = listOf("Non-GMO", "Organic", "GlobalGAP")
    )
    private fun getGrapesData() = CropKnowledge(
        cropId = "grapes",
        commonName = "Grapes",
        scientificName = "Vitis vinifera",
        arabicName = "عنب",
        emoji = "🍇",
        category = CropCategory.TREE.name,
        shortDescription = "Premium fruit crop for wine and table use. Requires well-drained soil, proper trellising, and careful canopy management.",
        images = listOf(
            "https://images.unsplash.com/photo-1537640538966-79f369143f8f",
            "https://images.unsplash.com/photo-1505919149-e9c5f8e9dd51"
        ),
        
        botanicalRequirements = BotanicalRequirements(
            temperature = TemperatureRequirement(
                optimalMin = 15.0,
                optimalMax = 30.0,
                absoluteMin = -2.0,
                absoluteMax = 40.0
            ),
            soilPH = SoilPHRequirement(min = 6.0, max = 7.5, optimal = 6.5),
            soilTypes = listOf("Well-drained loam", "Sandy loam", "Gravelly soil"),
            altitudeRange = Pair(0, 2500),
            sunlightHours = 7
        ),
        
        cultivationTimeline = CultivationTimeline(
            plantingMonthsStart = "December",
            plantingMonthsEnd = "March",
            harvestMonthsStart = "July",
            harvestMonthsEnd = "October",
            totalCycleDays = 120,
            growthStages = listOf(
                GrowthStage(
                    name = "Bud break",
                    duration = "March-April",
                    keyActivities = listOf("Monitor for frost", "Apply fungicides", "Begin irrigation"),
                    criticalFactors = listOf("Frost protection", "Water availability")
                ),
                GrowthStage(
                    name = "Flowering",
                    duration = "May",
                    keyActivities = listOf("Pollination management", "Water stress management", "Nutrient application"),
                    criticalFactors = listOf("Avoid water stress", "Adequate nutrition")
                ),
                GrowthStage(
                    name = "Fruit set to veraison",
                    duration = "June-July",
                    keyActivities = listOf("Canopy management", "Irrigation scheduling", "Pest monitoring"),
                    criticalFactors = listOf("Consistent moisture", "Disease prevention")
                ),
                GrowthStage(
                    name = "Veraison to harvest",
                    duration = "August-September",
                    keyActivities = listOf("Monitor ripeness", "Water management", "Bird netting"),
                    criticalFactors = listOf("Sugar accumulation", "Disease control")
                ),
                GrowthStage(
                    name = "Post-harvest",
                    duration = "October-November",
                    keyActivities = listOf("Pruning", "Soil amendments", "Disease cleanup"),
                    criticalFactors = listOf("Carbohydrate reserve buildup")
                )
            )
        ),
        
        nutrientBenchmarks = NutrientBenchmarks(
            nRemovalPerTon = 3.5,
            pRemovalPerTon = 1.0,
            kRemovalPerTon = 4.2,
            recommendedNPKRatio = "N:P:K = 1:0.5:1.2",
            organicAmendments = listOf("Compost", "Manure slurry"),
            micronutrients = listOf("Zinc", "Boron", "Magnesium", "Iron"),
            fertilizerSchedule = listOf(
                FertilizationStage(
                    stage = "Pre-planting",
                    timing = "Vineyard establishment",
                    npkAmount = "Focus on P, K, and Mg",
                    notes = "Build soil fertility before planting"
                ),
                FertilizationStage(
                    stage = "Young vines (1-2 years)",
                    timing = "Spring",
                    npkAmount = "30 kg/ha nitrogen max",
                    notes = "Avoid excessive nitrogen"
                ),
                FertilizationStage(
                    stage = "Bearing vines",
                    timing = "Multiple applications via fertigation",
                    npkAmount = "Adjust N-P-K-Ca-Mg by growth stage",
                    notes = "Use drip irrigation for precise delivery"
                )
            )
        ),
        
        waterNeeds = WaterNeeds(
            annualRequirement = 7000,
            peakDailyRequirement = 90.0,
            droughtSensitivity = DroughtSensitivity.MODERATE.name,
            criticalStages = listOf("Flowering to fruit set", "Veraison"),
            irrigationMethods = listOf("Drip irrigation", "Micro-sprinklers"),
            waterEfficiency = "Very high with drip systems"
        ),
        
        commonVarieties = listOf(
            "Cabernet Sauvignon",
            "Merlot",
            "Pinot Noir",
            "Chardonnay",
            "Sauvignon Blanc",
            "Syrah/Shiraz",
            "Thompson Seedless",
            "Flame Seedless"
        ),
        
        pestsAndDiseases = listOf(
            PestDisease(
                name = "Powdery Mildew",
                type = "Disease",
                severity = "High",
                symptoms = "White powdery coating on leaves, shoots, and berries",
                management = listOf(
                    "Apply sulfur or fungicides regularly",
                    "Ensure good air circulation",
                    "Remove infected material",
                    "Use resistant varieties"
                )
            ),
            PestDisease(
                name = "Downy Mildew",
                type = "Disease",
                severity = "High",
                symptoms = "Yellowish oil spots on leaves, white downy growth underneath",
                management = listOf(
                    "Apply preventive fungicides",
                    "Remove fallen leaves",
                    "Improve canopy air flow",
                    "Avoid overhead irrigation"
                )
            ),
            PestDisease(
                name = "Phylloxera",
                type = "Pest",
                severity = "High",
                symptoms = "Root galls, declining vine vigor, eventual death",
                management = listOf(
                    "Use resistant rootstocks",
                    "Quarantine affected areas",
                    "Soil fumigation",
                    "Replant with grafted vines"
                )
            ),
            PestDisease(
                name = "Grape Berry Moth",
                type = "Pest",
                severity = "Moderate",
                symptoms = "Larvae feeding on berries, webbing, fruit rot",
                management = listOf(
                    "Monitor with pheromone traps",
                    "Apply Bt or insecticides",
                    "Remove berry clusters post-harvest",
                    "Maintain vineyard sanitation"
                )
            )
        ),
        
        financialBenchmarks = FinancialBenchmarks(
            averageYieldPerHa = 10.0,
            yieldRange = Pair(5.0, 20.0),
            averageCostPerHa = 80000.0,
            laborDaysPerHa = 200,
            priceVolatility = PriceVolatility.HIGH.name,
            marketDemand = "High (wine and table)",
            exportPotential = true
        ),
        
        resources = listOf(
            ExternalResource(
                title = "Grape Production Guide",
                type = "PDF",
                url = "https://extension.psu.edu/grapes",
                source = "Penn State Extension"
            ),
            ExternalResource(
                title = "Viticulture and Enology",
                type = "Article",
                url = "https://wineserver.ucdavis.edu/",
                source = "UC Davis Viticulture"
            ),
            ExternalResource(
                title = "Integrated Pest Management for Grapes",
                type = "PDF",
                url = "https://ipm.ucanr.edu/PMG/selectnewpest.grapes.html",
                source = "UC IPM"
            )
        ),
        
        bestPractices = listOf(
            "Use resistant rootstocks for phylloxera protection",
            "Implement drip irrigation for water efficiency",
            "Prune annually for yield and quality balance",
            "Monitor canopy to ensure proper sun exposure",
            "Apply integrated pest management strategies"
        ),
        
        commonMistakes = listOf(
            "Over-irrigating during ripening period",
            "Excessive nitrogen leading to vigorous growth",
            "Poor canopy management reducing fruit quality",
            "Neglecting disease prevention",
            "Overcropping young vines"
        ),
        
        harvestingTips = listOf(
            "Test sugar levels (Brix) before harvest",
            "Harvest in cool morning hours",
            "Use sharp pruning shears",
            "Transport fruit quickly to avoid oxidation",
            "For table grapes, maintain stem attached"
        ),
        
        storageGuidelines = "Store table grapes at 0-2°C with 90-95% humidity for up to 2-3 months. Wine grapes should be processed immediately after harvest. Handle clusters gently to avoid bruising.",
        
        certificationOptions = listOf("Organic", "Biodynamic", "Sustainable Winegrowing")
    )
    private fun getOliveData() = CropKnowledge(
        cropId = "olive",
        commonName = "Olive",
        scientificName = "Olea europaea",
        arabicName = "زيتون",
        emoji = "🫒",
        category = CropCategory.TREE.name,
        shortDescription = "Ancient Mediterranean tree crop prized for oil and table olives. Drought-tolerant once established, requires well-drained soil.",
        images = listOf(
            "https://images.unsplash.com/photo-1474650863256-72ad47c0c92c",
            "https://images.unsplash.com/photo-1588314993226-6b18b8c67778"
        ),
        
        botanicalRequirements = BotanicalRequirements(
            temperature = TemperatureRequirement(
                optimalMin = 15.0,
                optimalMax = 25.0,
                absoluteMin = -7.0,
                absoluteMax = 40.0
            ),
            soilPH = SoilPHRequirement(min = 5.5, max = 8.0, optimal = 6.5),
            soilTypes = listOf("Well-drained loam", "Calcareous soil", "Rocky hillsides"),
            altitudeRange = Pair(0, 1500),
            sunlightHours = 7
        ),
        
        cultivationTimeline = CultivationTimeline(
            plantingMonthsStart = "November",
            plantingMonthsEnd = "March",
            harvestMonthsStart = "September",
            harvestMonthsEnd = "December",
            totalCycleDays = 240,
            growthStages = listOf(
                GrowthStage(
                    name = "Vegetative growth",
                    duration = "Spring",
                    keyActivities = listOf("Pruning", "Fertilization", "Irrigation"),
                    criticalFactors = listOf("Balanced nutrition", "Adequate water")
                ),
                GrowthStage(
                    name = "Flowering",
                    duration = "April-May",
                    keyActivities = listOf("Pollination monitoring", "Light irrigation"),
                    criticalFactors = listOf("Avoid water stress", "Wind for pollination")
                ),
                GrowthStage(
                    name = "Fruit development",
                    duration = "June-August",
                    keyActivities = listOf("Regular irrigation", "Pest management", "Nutrient monitoring"),
                    criticalFactors = listOf("Consistent moisture", "Disease prevention")
                ),
                GrowthStage(
                    name = "Oil accumulation",
                    duration = "September-November",
                    keyActivities = listOf("Reduce watering", "Monitor oil content", "Harvest planning"),
                    criticalFactors = listOf("Optimal harvest timing")
                ),
                GrowthStage(
                    name = "Dormancy",
                    duration = "Winter",
                    keyActivities = listOf("Minimal irrigation", "Disease management"),
                    criticalFactors = listOf("Frost protection if needed")
                )
            )
        ),
        
        nutrientBenchmarks = NutrientBenchmarks(
            nRemovalPerTon = 2.2,
            pRemovalPerTon = 0.5,
            kRemovalPerTon = 3.0,
            recommendedNPKRatio = "N:P:K = 4-7:1-2:3-6 kg per tree/year",
            organicAmendments = listOf("Compost", "Manure slurry every 2-4 years"),
            micronutrients = listOf("Boron", "Calcium", "Magnesium"),
            fertilizerSchedule = listOf(
                FertilizationStage(
                    stage = "Young trees (1-4 years)",
                    timing = "Spring and fall",
                    npkAmount = "100-600g nitrogen per tree increasing annually",
                    notes = "Focus on vegetative growth"
                ),
                FertilizationStage(
                    stage = "Mature trees",
                    timing = "Fall and winter",
                    npkAmount = "NPK 11-15-15 at 4-7 kg/tree",
                    notes = "Apply at 2-3 ft radius from trunk"
                ),
                FertilizationStage(
                    stage = "Bearing trees (irrigated)",
                    timing = "Split applications",
                    npkAmount = "150-200 kg N/ha, 50-100 kg P/ha, 200-300 kg K/ha",
                    notes = "Adjust based on leaf analysis"
                )
            )
        ),
        
        waterNeeds = WaterNeeds(
            annualRequirement = 8000,
            peakDailyRequirement =50.0,
            droughtSensitivity = DroughtSensitivity.LOW.name,
            criticalStages = listOf("Fruit development", "Oil accumulation"),
            irrigationMethods = listOf("Drip irrigation", "Micro-sprinklers"),
            waterEfficiency = "Very high - drought tolerant when established"
        ),
        
        commonVarieties = listOf(
            "Frantoio",
            "Arbequina",
            "Picual",
            "Koroneiki",
            "Leccino",
            "Manzanillo",
            "Mission",
            "Arbosana"
        ),
        
        pestsAndDiseases = listOf(
            PestDisease(
                name = "Olive Fruit Fly",
                type = "Pest",
                severity = "High",
                symptoms = "Dark spots on fruit, maggots inside, reduced oil quality",
                management = listOf(
                    "Use pheromone traps for monitoring",
                    "Apply bait sprays",
                    "Harvest early if infestation is high",
                    "Maintain orchard sanitation"
                )
            ),
            PestDisease(
                name = "Verticillium Wilt",
                type = "Disease",
                severity = "High",
                symptoms = "Leaf curl, discoloration, branch dieback, vascular browning",
                management = listOf(
                    "Remove and destroy infected trees",
                    "Avoid planting in infested soil",
                    "Use resistant rootstocks",
                    "Soil solarization"
                )
            ),
            PestDisease(
                name = "Peacock Spot (Olive Leaf Spot)",
                type = "Disease",
                severity = "Moderate",
                symptoms = "Small black spots on leaves, premature leaf drop",
                management = listOf(
                    "Apply copper fungicides",
                    "Improve air circulation through pruning",
                    "Remove fallen leaves",
                    "Avoid overhead irrigation"
                )
            ),
            PestDisease(
                name = "Scale Insects",
                type = "Pest",
                severity = "Moderate",
                symptoms = "Honeydew secretion, sooty mold, reduced vigor",
                management = listOf(
                    "Apply horticultural oil",
                    "Encourage beneficial insects",
                    "Prune heavily infested branches",
                    "Monitor regularly"
                )
            )
        ),
        
        financialBenchmarks = FinancialBenchmarks(
            averageYieldPerHa = 6.0,
            yieldRange = Pair(3.0, 12.0),
            averageCostPerHa = 60000.0,
            laborDaysPerHa = 140,
            priceVolatility = PriceVolatility.MODERATE.name,
            marketDemand = "High (oil and table)",
            exportPotential = true
        ),
        
        resources = listOf(
            ExternalResource(
                title = "Olive Production Manual",
                type = "PDF",
                url = "https://anrcatalog.ucanr.edu/Details.aspx?itemNo=3353",
                source = "UC Agriculture & Natural Resources"
            ),
            ExternalResource(
                title = "Olive Cultivation Guide",
                type = "Article",
                url = "https://www.oliveoilsource.com/olive-growing",
                source = "Olive Oil Source"
            ),
            ExternalResource(
                title = "Integrated Pest Management for Olives",
                type = "PDF",
                url = "https://www2.ipm.ucanr.edu/agriculture/olive/",
                source = "UC IPM"
            )
        ),
        
        bestPractices = listOf(
            "Plant in well-drained soil to prevent root diseases",
            "Prune annually to maintain tree shape and productivity",
            "Use drip irrigation for water efficiency",
            "Monitor for olive fruit fly during fruiting",
            "Harvest at optimal ripeness for intended use (oil vs. table)"
        ),
        
        commonMistakes = listOf(
            "Planting in poorly drained or waterlogged soil",
            "Over-irrigating leading to root problems",
            "Neglecting annual pruning",
            "Harvesting too late, reducing oil quality",
            "Ignoring early signs of verticillium wilt"
        ),
        
        harvestingTips = listOf(
            "For oil: harvest when 50-70% of fruit turns color",
            "For table olives: harvest when fully green or black",
            "Use mechanical harvesters or hand-picking",
            "Process within 24 hours for best oil quality",
            "Avoid bruising fruit during harvest"
        ),
        
        storageGuidelines = "Fresh olives must be cured before eating. For oil production, process immediately after harvest. Olive oil should be stored in dark, cool conditions (15-18°C) in airtight containers. Quality oil can last 18-24 months.",
        
        certificationOptions = listOf("Organic", "PDO (Protected Designation of Origin)", "PGI")
    )
    private fun getDatePalmData() = CropKnowledge(
        cropId = "date_palm",
        commonName = "Date Palm",
        scientificName = "Phoenix dactylifera",
        arabicName = "نخيل",
        emoji = "🌴",
        category = CropCategory.TREE.name,
        shortDescription = "Ancient desert tree bearing sweet nutritious dates. Highly drought-tolerant, thrives in arid climates with deep-rooted system.",
        images = listOf(
            "https://images.unsplash.com/photo-1587411768638-609ddf01f597",
            "https://images.unsplash.com/photo-1542601906990-b4d3fb778b09"
        ),
        
        botanicalRequirements = BotanicalRequirements(
            temperature = TemperatureRequirement(
                optimalMin = 20.0,
                optimalMax = 35.0,
                absoluteMin = -5.0,
                absoluteMax = 50.0
            ),
            soilPH = SoilPHRequirement(min = 7.0, max = 8.5, optimal = 7.5),
            soilTypes = listOf("Sandy loam", "Saline-tolerant", "Well-drained desert soil"),
            altitudeRange = Pair(0, 1500),
            sunlightHours = 9
        ),
        
        cultivationTimeline = CultivationTimeline(
            plantingMonthsStart = "February",
            plantingMonthsEnd = "April",
            harvestMonthsStart = "August",
            harvestMonthsEnd = "November",
            totalCycleDays = 240,
            growthStages = listOf(
                GrowthStage(
                    name = "Establishment (Year 1-4)",
                    duration = "First 4 years",
                    keyActivities = listOf("Deep watering", "Fertilization", "Removing offshoots"),
                    criticalFactors = listOf("Root establishment", "Proper nutrition")
                ),
                GrowthStage(
                    name = "Early bearing (Year 5-8)",
                    duration = "Years 5-8",
                    keyActivities = listOf("First harvests", "Pollination management", "Nutrient boost"),
                    criticalFactors = listOf("Balanced nutrition", "Proper pollination")
                ),
                GrowthStage(
                    name = "Full production (Year 15+)",
                    duration = "Year 15-50",
                    keyActivities = listOf("Regular harvesting", "Bunch management", "Off-shoot removal"),
                    criticalFactors = listOf("Maintain tree health", "Quality fruit production")
                ),
                GrowthStage(
                    name = "Pollination",
                    duration = "Spring",
                    keyActivities = listOf("Manual pollination", "Tie male flowers to female"),
                    criticalFactors = listOf("Timing", "60-80% flower coverage")
                ),
                GrowthStage(
                    name = "Fruit development",
                    duration = "Summer (5-7 months)",
                    keyActivities = listOf("Thinning bunches", "Pest management", "Irrigation"),
                    criticalFactors = listOf("Adequate water during growth", "Heat for ripening")
                )
            )
        ),
        
        nutrientBenchmarks = NutrientBenchmarks(
            nRemovalPerTon = 4.5,
            pRemovalPerTon = 1.2,
            kRemovalPerTon = 5.5,
            recommendedNPKRatio = "Young: 3-1-3, Bearing: 2-1-3, Mature: 2-1-4",
            organicAmendments = listOf("Composted manure 20-40 kg/tree annually"),
            micronutrients = listOf("Iron", "Manganese", "Zinc", "Boron"),
            fertilizerSchedule = listOf(
                FertilizationStage(
                    stage = "Young palms (0-4 years)",
                    timing = "Monthly",
                    npkAmount = "100-500g per palm, NPK 3-1-3",
                    notes = "Focus on establishment and growth"
                ),
                FertilizationStage(
                    stage = "Bearing palms (5-15 years)",
                    timing = "3-4 times annually",
                    npkAmount = "1-3 kg per palm, NPK 2-1-3",
                    notes = "Support fruit production"
                ),
                FertilizationStage(
                    stage = "Mature palms (15+ years)",
                    timing = "Annually",
                    npkAmount = "3-6 kg per palm, NPK 2-1-4",
                    notes = "Adjust based on yield"
                ),
                FertilizationStage(
                    stage = "Application method",
                    timing = "All stages",
                    npkAmount = "Spread under canopy away from trunk",
                    notes = "Irrigate immediately after application"
                )
            )
        ),
        
        waterNeeds = WaterNeeds(
            annualRequirement = 15000,
            peakDailyRequirement = 180.0,
            droughtSensitivity = DroughtSensitivity.LOW.name,
            criticalStages = listOf("Fruit growth", "Extreme heat periods"),
            irrigationMethods = listOf("Drip irrigation", "Flood irrigation", "Basin irrigation"),
            waterEfficiency = "Moderate - deep roots access groundwater"
        ),
        
        commonVarieties = listOf(
            "Medjool",
            "Deglet Noor",
            "Barhi",
            "Khalas",
            "Fard",
            "Halawy",
            "Dayri",
            "Zahidi"
        ),
        
        pestsAndDiseases = listOf(
            PestDisease(
                name = "Red Palm Weevil",
                type = "Pest",
                severity = "High",
                symptoms = "Wilting fronds, oozing from trunk, tunneling damage",
                management = listOf(
                    "Use pheromone traps for early detection",
                    "Inject insecticides into trunk",
                    "Remove and destroy infested palms",
                    "Maintain palm health to prevent attack"
                )
            ),
            PestDisease(
                name = "Dubas Bug",
                type = "Pest",
                severity = "Moderate",
                symptoms = "Honeydew secretion, sooty mold, reduced photosynthesis",
                management = listOf(
                    "Monitor populations regularly",
                    "Apply insecticidal soap",
                    "Encourage natural predators",
                    "Maintain tree vigor"
                )
            ),
            PestDisease(
                name = "Bayoud Disease (Fusarium)",
                type = "Disease",
                severity = "High",
                symptoms = "Leaf yellowing and death, vascular wilt, palm death",
                management = listOf(
                    "Use resistant varieties",
                    "Avoid planting in infested areas",
                    "Destroy infected palms",
                    "Quarantine measures"
                )
            ),
            PestDisease(
                name = "Black Scorch",
                type = "Disease",
                severity = "Moderate",
                symptoms = "Necrosis on leaves and inflorescences, trunk damage",
                management = listOf(
                    "Remove infected material",
                    "Apply fungicides",
                    "Improve drainage",
                    "Avoid mechanical injury"
                )
            )
        ),
        
        financialBenchmarks = FinancialBenchmarks(
            averageYieldPerHa = 5.0,
            yieldRange = Pair(2.0, 8.0),
            averageCostPerHa = 70000.0,
            laborDaysPerHa = 180,
            priceVolatility = PriceVolatility.LOW.name,
            marketDemand = "High (Middle East, N. Africa, global export)",
            exportPotential = true
        ),
        
        resources = listOf(
            ExternalResource(
                title = "Date Palm Cultivation Guide",
                type = "PDF",
                url = "https://www.fao.org/3/Y4360E/y4360e00.htm",
                source = "FAO"
            ),
            ExternalResource(
                title = "Date Palm Production and Protection",
                type = "Article",
                url = "https://www.cabdirect.org/cabdirect/welcome",
                source = "CAB International"
            ),
            ExternalResource(
                title = "Integrated Pest Management in Date Palms",
                type = "PDF",
                url = "https://ipm.ucanr.edu/PMG/selectnewpest.dates.html",
                source = "UC IPM"
            )
        ),
        
        bestPractices = listOf(
            "Ensure proper male to female palm ratio (1:40-50) for pollination",
            "Thin fruit bunches to 6-8 per palm for quality",
            "Remove dead fronds and offshoots regularly",
            "Use drip irrigation for water efficiency in modern orchards",
            "Monitor for red palm weevil with pheromone traps"
        ),
        
        commonMistakes = listOf(
            "Inadequate pollination reducing fruit set",
            "Over-crowding with too many palms",
            "Not thinning bunches, reducing fruit size",
            "Ignoring red palm weevil symptoms",
            "Poor drainage in clay soils"
        ),
        
        harvestingTips = listOf(
            "Harvest dates at desired ripeness stage (Khalal, Rutab, or Tamar)",
            "Use climbing equipment or mechanical lifts safely",
            "Cut entire bunches or pick individual dates",
            "Handle carefully to avoid bruising",
            "Sort and grade immediately after harvest"
        ),
        
        storageGuidelines = "Fresh dates (Rutab stage) should be refrigerated at 0°C and consumed within weeks. Dried dates (Tamar stage) can be stored at room temperature in airtight containers for months or refrigerated for extended storage up to 1 year.",
        
        certificationOptions = listOf("Organic", "Fair Trade", "GlobalGAP")
    )
    
    private fun getPotatoData() = CropKnowledge(
        cropId = "potato",
        commonName = "Potato",
        scientificName = "Solanum tuberosum",
        arabicName = "بطاطس",
        emoji = "🥔",
        category = CropCategory.VEGETABLE.name,
        shortDescription = "Tuberous crop and staple food worldwide. Thrives in cool climates with well-drained soil and consistent moisture.",
        images = listOf(
            "https://images.unsplash.com/photo-1518977676601-b53f82aba655",
            "https://images.unsplash.com/photo-1596956470007-2bf6095601e4"
        ),
        
        botanicalRequirements = BotanicalRequirements(
            temperature = TemperatureRequirement(
                optimalMin = 15.0,
                optimalMax = 20.0,
                absoluteMin = 7.0,
                absoluteMax = 30.0
            ),
            soilPH = SoilPHRequirement(min = 5.2, max = 6.5, optimal = 5.8),
            soilTypes = listOf("Sandy loam", "Loamy", "Well-drained silt loam"),
            altitudeRange = Pair(0, 3000),
            sunlightHours = 6
        ),
        
        cultivationTimeline = CultivationTimeline(
            plantingMonthsStart = "February",
            plantingMonthsEnd = "April",
            harvestMonthsStart = "June",
            harvestMonthsEnd = "October",
            totalCycleDays = 120,
            growthStages = listOf(
                GrowthStage(
                    name = "Sprouting",
                    duration = "15-20 days",
                    keyActivities = listOf("Light irrigation", "Weed control", "Monitor emergence"),
                    criticalFactors = listOf("Soil moisture 70-80% FC", "Soil temperature >10°C")
                ),
                GrowthStage(
                    name = "Vegetative Growth",
                    duration = "30-40 days",
                    keyActivities = listOf("Increase irrigation", "First fertilization", "Hilling"),
                    criticalFactors = listOf("Maintain soil moisture", "Prevent nutrient deficiency")
                ),
                GrowthStage(
                    name = "Tuber Initiation",
                    duration = "10-14 days",
                    keyActivities = listOf("Critical irrigation period", "Monitor for diseases"),
                    criticalFactors = listOf("80-90% soil moisture", "Prevent water stress")
                ),
                GrowthStage(
                    name = "Tuber Bulking",
                    duration = "40-60 days",
                    keyActivities = listOf("Peak water demand", "Disease management", "Nutrient supply"),
                    criticalFactors = listOf("Consistent moisture", "Balanced nutrition")
                ),
                GrowthStage(
                    name = "Maturation",
                    duration = "15-20 days",
                    keyActivities = listOf("Reduce watering", "Vine desiccation"),
                    criticalFactors = listOf("Skin set", "Harvest readiness")
                )
            )
        ),
        
        nutrientBenchmarks = NutrientBenchmarks(
            nRemovalPerTon = 3.5,
            pRemovalPerTon = 0.6,
            kRemovalPerTon = 4.5,
            recommendedNPKRatio = "10-20-20",
            organicAmendments = listOf("Compost", "Well-rotted FYM 20-40 t/ha"),
            micronutrients = listOf("Zinc", "Boron", "Magnesium"),
            fertilizerSchedule = listOf(
                FertilizationStage(
                    stage = "Pre-planting",
                    timing = "At soil preparation",
                    npkAmount = "10-20-20 base application",
                    notes = "Incorporate phosphorus and potassium fully"
                ),
                FertilizationStage(
                    stage = "At planting",
                    timing = "Seed placement",
                    npkAmount = "Starter 12-24-12",
                    notes = "Band application near seed tubers"
                ),
                FertilizationStage(
                    stage = "Side-dressing",
                    timing = "30 days after planting",
                    npkAmount = "16-16-16 or split nitrogen",
                    notes = "Avoid over-nitrogen to prevent excessive foliage"
                ),
                FertilizationStage(
                    stage = "Tuber bulking",
                    timing = "50-60 days after planting",
                    npkAmount = "0-0-50 or potassium boost",
                    notes = "Focus on potassium for tuber quality"
                )
            )
        ),
        
        waterNeeds = WaterNeeds(
            annualRequirement = 6000,
            peakDailyRequirement = 50.0,
            droughtSensitivity = DroughtSensitivity.HIGH.name,
            criticalStages = listOf("Tuber initiation", "Tuber bulking"),
            irrigationMethods = listOf("Drip irrigation", "Sprinkler", "Furrow irrigation"),
            waterEfficiency = "High with drip, moderate with sprinkler"
        ),
        
        commonVarieties = listOf(
            "Russet Burbank",
            "Kennebec",
            "Red Pontiac",
            "Yukon Gold",
            "Asterix",
            "Belete",
            "Agria",
            "Lady Rosetta"
        ),
        
        pestsAndDiseases = listOf(
            PestDisease(
                name = "Late Blight",
                type = "Disease",
                severity = "High",
                symptoms = "Dark water-soaked spots on leaves and tubers, rapid defoliation",
                management = listOf(
                    "Plant resistant varieties",
                    "Apply fungicides during wet periods",
                    "Remove infected plants immediately",
                    "Ensure good drainage and air circulation"
                )
            ),
            PestDisease(
                name = "Early Blight",
                type = "Disease",
                severity = "Moderate",
                symptoms = "Brown spots with concentric rings on older leaves, sunken lesions on tubers",
                management = listOf(
                    "Crop rotation (3-4 years)",
                    "Remove crop debris",
                    "Apply copper fungicides",
                    "Maintain plant vigor with proper nutrition"
                )
            ),
            PestDisease(
                name = "Colorado Potato Beetle",
                type = "Pest",
                severity = "High",
                symptoms = "Yellow-orange beetles with black stripes, defoliation",
                management = listOf(
                    "Hand-pick beetles and larvae",
                    "Crop rotation",
                    "Use row covers",
                    "Apply biological insecticides (Bt)"
                )
            ),
            PestDisease(
                name = "Potato Virus Y (PVY)",
                type = "Disease",
                severity = "Moderate",
                symptoms = "Mosaic patterns, leaf distortion, stunted growth",
                management = listOf(
                    "Use certified virus-free seed",
                    "Control aphid vectors",
                    "Remove infected plants",
                    "Avoid planting near tomatoes or peppers"
                )
            )
        ),
        
        financialBenchmarks = FinancialBenchmarks(
            averageYieldPerHa = 30.0,
            yieldRange = Pair(20.0, 50.0),
            averageCostPerHa = 40000.0,
            laborDaysPerHa = 120,
            priceVolatility = PriceVolatility.MODERATE.name,
            marketDemand = "Very High",
            exportPotential = true
        ),
        
        resources = listOf(
            ExternalResource(
                title = "Potato Production Systems",
                type = "PDF",
                url = "https://www.fao.org/3/i6386e/i6386e.pdf",
                source = "FAO"
            ),
            ExternalResource(
                title = "Integrated Pest Management for Potatoes",
                type = "Article",
                url = "https://ipm.ucanr.edu/PMG/selectnewpest.potatoes.html",
                source = "UC IPM"
            ),
            ExternalResource(
                title = "Potato Handbook - Cultivation Guide",
                type = "PDF",
                url = "https://cipotato.org/potato/",
                source = "International Potato Center"
            )
        ),
        
        bestPractices = listOf(
            "Use certified disease-free  seed potatoes",
            "Ensure proper soil drainage to prevent waterlogging",
            "Hill soil around plants to prevent greening of tubers",
            "Rotate crops to break pest and disease cycles",
            "Monitor soil moisture regularly during critical stages"
        ),
        
        commonMistakes = listOf(
            "Planting in poorly drained or compacted soil",
            "Using non-certified or diseased seed tubers",
            "Irregular watering leading to growth cracks",
            "Over-fertilizing with nitrogen",
            "Harvesting too early before skin set"
        ),
        
        harvestingTips = listOf(
            "Wait 2-3 weeks after vine death for skin to set",
            "Harvest in dry conditions to reduce disease",
            "Handle tubers carefully to avoid bruising",
            "Cure tubers at 10-15°C for 1-2 weeks",
            "Remove damaged tubers before storage"
        ),
        
        storageGuidelines = "Store at 4-10°C with 90-95% humidity in a dark, well-ventilated area. Avoid temperatures below 4°C to prevent sugar accumulation. Properly stored potatoes can last 4-6 months.",
        
        certificationOptions = listOf("GlobalGAP", "Organic", "Seed Certification")
    )
    private fun getTomatoData() = CropKnowledge(
        cropId = "tomato",
        commonName = "Tomato",
        scientificName = "Solanum lycopersicum",
        arabicName = "طماطم",
        emoji = "🍅",
        category = CropCategory.VEGETABLE.name,
        shortDescription = "World's most popular fruit vegetable.Versatile crop grown for fresh market and processing. Requires warm temperatures and consistent care.",
        images = listOf(
            "https://images.unsplash.com/photo-1546470427-227e553106a2",
            "https://images.unsplash.com/photo-1592924357228-91a4daadcfea"
        ),
        
        botanicalRequirements = BotanicalRequirements(
            temperature = TemperatureRequirement(
                optimalMin = 18.0,
                optimalMax = 27.0,
                absoluteMin = 10.0,
                absoluteMax = 35.0
            ),
            soilPH = SoilPHRequirement(min = 6.0, max = 6.8, optimal = 6.5),
            soilTypes = listOf("Loamy", "Sandy loam", "Well-drained clay loam"),
            altitudeRange = Pair(0, 2000),
            sunlightHours = 8
        ),
        
        cultivationTimeline = CultivationTimeline(
            plantingMonthsStart = "March",
            plantingMonthsEnd = "May",
            harvestMonthsStart = "June",
            harvestMonthsEnd = "October",
            totalCycleDays = 90,
            growthStages = listOf(
                GrowthStage(
                    name = "Seedling",
                    duration = "15-25 days",
                    keyActivities = listOf("Light watering", "Hardening off", "Transplanting"),
                    criticalFactors = listOf("Prevent damping off", "Moderate phosphorus for roots")
                ),
                GrowthStage(
                    name = "Vegetative",
                    duration = "25-40 days",
                    keyActivities = listOf("Regular watering", "Staking/caging", "Pruning suckers"),
                    criticalFactors = listOf("Balanced NPK 10-10-10", "Prevent wilts")
                ),
                GrowthStage(
                    name = "Flowering",
                    duration = "10-14 days",
                    keyActivities = listOf("Reduce nitrogen", "Increase P-K", "Pollination support"),
                    criticalFactors = listOf("NPK 5-10-10", "Adequate calcium", "Consistent moisture")
                ),
                GrowthStage(
                    name = "Fruit Development",
                    duration = "30-45 days",
                    keyActivities = listOf("Peak water demand", "Support fruit weight", "Monitor diseases"),
                    criticalFactors = listOf("High potassium (NPK 5-10-10)", "Prevent blossom end rot")
                ),
                GrowthStage(
                    name = "Ripening & Harvest",
                    duration = "Continuous",
                    keyActivities = listOf("Regular picking", "Disease management", "Maintain plant health"),
                    criticalFactors = listOf("Consistent watering", "Post-harvest applications")
                )
            )
        ),
        
        nutrientBenchmarks = NutrientBenchmarks(
            nRemovalPerTon = 2.7,
            pRemovalPerTon = 0.45,
            kRemovalPerTon = 4.0,
            recommendedNPKRatio = "10-10-10 (vegetative), 5-10-10 (fruiting)",
            organicAmendments = listOf("Compost", "Aged manure", "Bone meal"),
            micronutrients = listOf("Calcium", "Magnesium", "Boron", "Zinc"),
            fertilizerSchedule = listOf(
                FertilizationStage(
                    stage = "Pre-planting",
                    timing = "Soil preparation",
                    npkAmount = "5-5-5 organic blend",
                    notes = "Mix compost into planting holes"
                ),
                FertilizationStage(
                    stage = "Seedling/Transplanting",
                    timing = "At transplant",
                    npkAmount = "4-12-4 or 5-10-5 starter",
                    notes = "Phosphorus for root development"
                ),
                FertilizationStage(
                    stage = "Vegetative growth",
                    timing = "Every 2-3 weeks",
                    npkAmount = "10-10-10 balanced",
                    notes = "Support leaf and stem growth"
                ),
                FertilizationStage(
                    stage = "Flowering & fruiting",
                    timing = "Weekly during fruiting",
                    npkAmount = "5-10-10 or 6-8-12",
                    notes = "Reduce N, increase P and K for fruit quality"
                )
            )
        ),
        
        waterNeeds = WaterNeeds(
            annualRequirement = 6500,
            peakDailyRequirement = 45.0,
            droughtSensitivity = DroughtSensitivity.HIGH.name,
            criticalStages = listOf("Flowering", "Fruit development"),
            irrigationMethods = listOf("Drip irrigation", "Soaker hoses", "Mulched furrow"),
            waterEfficiency = "Very high with drip, moderate with overhead"
        ),
        
        commonVarieties = listOf(
            "Cherokee Purple",
            "Brandywine",
            "Sungold (cherry)",
            "Black Cherry",
            "Roma (paste)",
            "San Marzano",
            "Beefsteak",
            "Early Girl",
            "Celebrity",
            "Better Boy",
            "Sweet 100",
            "Juliet"
        ),
        
        pestsAndDiseases = listOf(
            PestDisease(
                name = "Tomato Hornworm",
                type = "Pest",
                severity = "High",
                symptoms = "Large green caterpillars, rapid defoliation, holes in fruit",
                management = listOf(
                    "Hand-pick caterpillars",
                    "Use Bt (Bacillus thuringiensis)",
                    "Encourage parasitic wasps",
                    "Till garden in fall to destroy pupae"
                )
            ),
            PestDisease(
                name = "Aphids",
                type = "Pest",
                severity = "Moderate",
                symptoms = "Curled leaves, sticky honeydew, stunted growth, virus transmission",
                management = listOf(
                    "Spray with water",
                    "Introduce ladybugs",
                    "Apply insecticidal soap or neem oil",
                    "Use reflective mulches"
                )
            ),
            PestDisease(
                name = "Early Blight",
                type = "Disease",
                severity = "High",
                symptoms = "Dark spots with concentric rings on lower leaves, defoliation",
                management = listOf(
                    "Remove infected leaves promptly",
                    "Apply copper fungicide at first sign",
                    "Rotate crops",
                    "Mulch to prevent soil splash"
                )
            ),
            PestDisease(
                name = "Late Blight",
                type = "Disease",
                severity = "High",
                symptoms = "Dark lesions on leaves and stems, white mold, fruit rot",
                management = listOf(
                    "Use resistant varieties",
                    "Remove infected plants immediately",
                    "Apply preventive fungicides",
                    "Ensure good air circulation"
                )
            ),
            PestDisease(
                name = "Fusarium Wilt",
                type = "Disease",
                severity = "High",
                symptoms = "Yellowing and wilting on one side, vascular discoloration",
                management = listOf(
                    "Plant resistant varieties (VFN)",
                    "Solarize soil",
                    "Practice crop rotation",
                    "Avoid overhead watering"
                )
            ),
            PestDisease(
                name = "Blossom End Rot",
                type = "Disorder",
                severity = "Moderate",
                symptoms = "Dark sunken spot on blossom end of fruit",
                management = listOf(
                    "Maintain consistent watering",
                    "Add calcium to soil",
                    "Mulch to regulate moisture",
                    "Avoid excess nitrogen"
                )
            )
        ),
        
        financialBenchmarks = FinancialBenchmarks(
            averageYieldPerHa = 45.0,
            yieldRange = Pair(30.0, 70.0),
            averageCostPerHa = 50000.0,
            laborDaysPerHa = 150,
            priceVolatility = PriceVolatility.MODERATE.name,
            marketDemand = "Very High",
            exportPotential = true
        ),
        
        resources = listOf(
            ExternalResource(
                title = "Tomato Production Guide",
                type = "PDF",
                url = "https://extension.psu.edu/tomato-production",
                source = "Penn State Extension"
            ),
            ExternalResource(
                title = "Integrated Pest Management for Tomatoes",
                type = "Article",
                url = "https://ipm.ucanr.edu/PMG/selectnewpest.tomatoes.html",
                source = "UC IPM"
            ),
            ExternalResource(
                title = "Tomato Diseases and Disorders",
                type = "PDF",
                url = "https://extension.umn.edu/diseases/tomato-diseases",
                source = "University of Minnesota"
            ),
            ExternalResource(
                title = "Growing Tomatoes Organically",
                type = "Video",
                url = "https://www.youtube.com/gardentomatoes",
                source = "Organic Gardening"
            )
        ),
        
        bestPractices = listOf(
            "Stake or cage plants for support and better air circulation",
            "Water at base to keep foliage dry and prevent disease",
            "Mulch with 2-4 inches of organic material",
            "Prune suckers for indeterminate varieties",
            "Rotate planting locations annually to prevent soil-borne diseases"
        ),
        
        commonMistakes = listOf(
            "Overwatering leading to root rot",
            "Planting too early before soil warms",
            "Not providing support for heavy fruit",
            "Overhead watering that promotes disease",
            "Over-fertilizing with nitrogen"
        ),
        
        harvestingTips = listOf(
            "Pick when fruit is fully colored but still firm",
            "Harvest regularly to encourage continued production",
            "Use pruning shears to avoid damaging plants",
            "Handle fruit gently to prevent bruising",
            "Harvest before first frost"
        ),
        
        storageGuidelines = "Store ripe tomatoes at room temperature away from sunlight. Refrigeration stops ripening and reduces flavor. Use within 5-7 days for best quality. Green tomatoes can be ripened indoors at 65-70°F.",
        
        certificationOptions = listOf("Organic", "GlobalGAP", "Fair Trade")
    )
    private fun getWatermelonData() = CropKnowledge(
        cropId = "watermelon",
        commonName = "Watermelon",
        scientificName = "Citrullus lanatus",
        arabicName = "دلاح",
        emoji = "🍉",
        category = CropCategory.VEGETABLE.name,
        shortDescription = "Refreshing summer fruit crop. Requires warm temperatures, ample water, and well-drained sandy loam soil for optimal sweetness.",
        images = listOf(
            "https://images.unsplash.com/photo-1587049352846-4a222e784720",
            "https://images.unsplash.com/photo-1582281298055-e25b95e0c896"
        ),
        
        botanicalRequirements = BotanicalRequirements(
            temperature = TemperatureRequirement(
                optimalMin = 21.0,
                optimalMax = 30.0,
                absoluteMin = 15.0,
                absoluteMax = 35.0
            ),
            soilPH = SoilPHRequirement(min = 6.0, max = 7.0, optimal = 6.5),
            soilTypes = listOf("Sandy loam", "Loamy", "Well-drained sandy soil"),
            altitudeRange = Pair(0, 1500),
            sunlightHours = 8
        ),
        
        cultivationTimeline = CultivationTimeline(
            plantingMonthsStart = "March",
            plantingMonthsEnd = "May",
            harvestMonthsStart = "June",
            harvestMonthsEnd = "September",
            totalCycleDays = 90,
            growthStages = listOf(
                GrowthStage(
                    name = "Germination",
                    duration = "5-10 days",
                    keyActivities = listOf("Maintain soil moisture", "Warm soil temperature", "Weed control"),
                    criticalFactors = listOf("Soil temp >20°C", "Consistent moisture")
                ),
                GrowthStage(
                    name = "Vine Development",
                    duration = "20-30 days",
                    keyActivities = listOf("Nitrogen fertilization", "Irrigation", "Training vines"),
                    criticalFactors = listOf("Balanced NPK", "Prevent water stress")
                ),
                GrowthStage(
                    name = "Flowering",
                    duration = "10-15 days",
                    keyActivities = listOf("Pollination support", "Reduce nitrogen", "Increase P-K"),
                    criticalFactors = listOf("Bee activity", "Adequate nutrition")
                ),
                GrowthStage(
                    name = "Fruit Set & Development",
                    duration = "30-40 days",
                    keyActivities = listOf("Regular irrigation", "Fruit monitoring", "Pest management"),
                    criticalFactors = listOf("Consistent water", "Prevent fruit cracking")
                ),
                GrowthStage(
                    name = "Ripening",
                    duration = "10-15 days",
                    keyActivities = listOf("Reduce watering", "Monitor sugar content", "Harvest prep"),
                    criticalFactors = listOf("Check ground spot", "Test for ripeness")
                )
            )
        ),
        
        nutrientBenchmarks = NutrientBenchmarks(
            nRemovalPerTon = 2.5,
            pRemovalPerTon = 0.8,
            kRemovalPerTon = 3.5,
            recommendedNPKRatio = "150:55:55 kg/ha",
            organicAmendments = listOf("FYM 20 t/ha", "Compost"),
            micronutrients = listOf("Boron", "Calcium", "Magnesium"),
            fertilizerSchedule = listOf(
                FertilizationStage(
                    stage = "Basal application",
                    timing = "At planting",
                    npkAmount = "Full P and K, 30% N",
                    notes = "Mix with soil before planting"
                ),
                FertilizationStage(
                    stage = "Vine growth",
                    timing = "20-25 days after sowing",
                    npkAmount = "40% nitrogen",
                    notes = "Side-dress near plants"
                ),
                FertilizationStage(
                    stage = "Flowering & fruit set",
                    timing = "40-45 days after sowing",
                    npkAmount = "Remaining 30% N + extra K",
                    notes = "Boost potassium for fruit quality"
                )
            )
        ),
        
        waterNeeds = WaterNeeds(
            annualRequirement = 5500,
            peakDailyRequirement = 60.0,
            droughtSensitivity = DroughtSensitivity.MODERATE.name,
            criticalStages = listOf("Flowering", "Fruit development"),
            irrigationMethods = listOf("Drip irrigation", "Furrow irrigation"),
            waterEfficiency = "High with drip, moderate with furrow"
        ),
        
        commonVarieties = listOf(
            "Sugar Baby",
            "Crimson Sweet",
            "Charleston Gray",
            "Jubilee",
            "PKM 1",
            "Arka Manik",
            "Arka Jyoti",
            "Pusa Bedana"
        ),
        
        pestsAndDiseases = listOf(
            PestDisease(
                name = "Fruit Fly",
                type = "Pest",
                severity = "High",
                symptoms = "Punctures in fruit, maggots inside, fruit rot",
                management = listOf(
                    "Use  pheromone traps",
                    "Remove and destroy affected fruits",
                    "Apply bait sprays",
                    "Avoid planting in rainy season"
                )
            ),
            PestDisease(
                name = "Aphids",
                type = "Pest",
                severity = "Moderate",
                symptoms = "Curled leaves, sticky honeydew, virus transmission",
                management = listOf(
                    "Spray with neem oil",
                    "Introduce beneficial insects",
                    "Use reflective mulch",
                    "Maintain plant vigor"
                )
            ),
            PestDisease(
                name = "Fusarium Wilt",
                type = "Disease",
                severity = "High",
                symptoms = "Wilting of vines, yellowing leaves, vascular browning",
                management = listOf(
                    "Use resistant varieties",
                    "Crop rotation (3-4 years)",
                    "Soil solarization",
                    "Remove infected plants"
                )
            ),
            PestDisease(
                name = "Anthracnose",
                type = "Disease",
                severity = "Moderate",
                symptoms = "Brown spots on leaves and fruit, sunken lesions",
                management = listOf(
                    "Apply copper fungicides",
                    "Remove crop debris",
                    "Ensure good air circulation",
                    "Avoid overhead irrigation"
                )
            )
        ),
        
        financialBenchmarks = FinancialBenchmarks(
            averageYieldPerHa = 35.0,
            yieldRange = Pair(20.0, 65.0),
            averageCostPerHa = 35000.0,
            laborDaysPerHa = 90,
            priceVolatility = PriceVolatility.HIGH.name,
            marketDemand = "High (seasonal)",
            exportPotential = true
        ),
        
        resources = listOf(
            ExternalResource(
                title  = "Watermelon Production Guide",
                type = "PDF",
                url = "https://extension.uga.edu/publications/detail.html?number=C963",
                source = "University of Georgia Extension"
            ),
            ExternalResource(
                title = "Watermelon Pest Management",
                type = "Article",
                url = "https://ipm.ucanr.edu/PMG/selectnewpest.watermelon.html",
                source = "UC IPM"
            ),
            ExternalResource(
                title = "Watermelon Cultivation Techniques",
                type = "PDF",
                url = "https://tnau.ac.in/tech/horticulture/watermelon.pdf",
                source = "TNAU"
            )
        ),
        
        bestPractices = listOf(
            "Plant in well-drained sandy loam soil",
            "Provide consistent irrigation during fruiting",
            "Use mulch to conserve moisture and control weeds",
            "Space plants 1-1.5m apart for optimal yields",
            "Monitor for pests and diseases weekly"
        ),
        
        commonMistakes = listOf(
            "Planting in cold soil leading to poor germination",
            "Irregular watering causing fruit cracking",
            "Over-fertilizing with nitrogen reducing sweetness",
            "Harvesting too early before full ripeness",
            "Poor drainage causing root rot"
        ),
        
        harvestingTips = listOf(
            "Check ground spot - should be creamy yellow",
            "Listen for hollow sound when thumped",
            "Look for dried tendril near fruit stem",
            "Harvest in morning for best quality",
            "Cut with sharp knife, leave 2-3 inches of stem"
        ),
        
        storageGuidelines = "Store whole watermelons at 10-15°C for up to 2-3 weeks. Once cut, refrigerate covered pieces and consume within 3-5 days. Avoid temperatures below 10°C to prevent chilling injury.",
        
        certificationOptions = listOf("Organic", "GlobalGAP")
    )
    
    private fun createPlaceholderCrop(
        id: String,
        name: String,
        scientific: String,
        arabic: String,
        emoji: String,
        category: CropCategory
    ): CropKnowledge {
        // Simplified placeholder - will be replaced with full data
        return CropKnowledge(
            cropId = id,
            commonName = name,
            scientificName = scientific,
            arabicName = arabic,
            emoji = emoji,
            category = category.name,
            shortDescription = "Detailed information coming soon...",
            images = listOf(),
            botanicalRequirements = BotanicalRequirements(
                temperature = TemperatureRequirement(15.0, 25.0, 5.0, 35.0),
                soilPH = SoilPHRequirement(6.0, 7.0, 6.5),
                soilTypes = listOf("Loamy"),
                altitudeRange = Pair(0, 1000),
                sunlightHours = 6
            ),
            cultivationTimeline = CultivationTimeline(
                plantingMonthsStart = "January",
                plantingMonthsEnd = "March",
                harvestMonthsStart = "June",
                harvestMonthsEnd = "September",
                totalCycleDays = 120,
                growthStages = listOf()
            ),
            nutrientBenchmarks = NutrientBenchmarks(
                nRemovalPerTon = 4.0,
                pRemovalPerTon = 1.5,
                kRemovalPerTon = 5.0,
                recommendedNPKRatio = "15-15-15",
                organicAmendments = listOf("Compost"),
                micronutrients = listOf("Zn", "B"),
                fertilizerSchedule = listOf()
            ),
            waterNeeds = WaterNeeds(
                annualRequirement = 5000,
                peakDailyRequirement = 40.0,
                droughtSensitivity = DroughtSensitivity.MODERATE.name,
                criticalStages = listOf("Flowering"),
                irrigationMethods = listOf("Drip", "Sprinkler"),
                waterEfficiency = "Moderate"
            ),
            commonVarieties = listOf(),
            pestsAndDiseases = listOf(),
            financialBenchmarks = FinancialBenchmarks(
                averageYieldPerHa = 20.0,
                yieldRange = Pair(15.0, 30.0),
                averageCostPerHa = 35000.0,
                laborDaysPerHa = 80,
                priceVolatility = PriceVolatility.MODERATE.name,
                marketDemand = "Moderate",
                exportPotential = false
            ),
            resources = listOf(),
            bestPractices = listOf(),
            commonMistakes = listOf(),
            harvestingTips = listOf(),
            storageGuidelines = "",
            certificationOptions = listOf()
        )
    }
}
