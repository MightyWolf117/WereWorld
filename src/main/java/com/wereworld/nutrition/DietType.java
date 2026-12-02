package com.wereworld.nutrition;

public enum DietType {
    NONE,
    BALANCED,   // >10 alimentos mixtos (animal + vegetal): +10% todas las estadísticas
    CARNIVORE,  // Mayoría solo animales: +15% estadísticas ofensivas
    VEGETARIAN  // Mayoría solo vegetales: +15% estadísticas defensivas
}
