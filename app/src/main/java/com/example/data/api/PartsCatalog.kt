package com.example.data.api

data class CatalogPart(
    val partNumber: String,
    val name: String,
    val brand: String,
    val category: String,
    val description: String,
    val price: Double,
    val typicalQty: Int,
    val standardFaultRelation: String
)

data class PartsOrderItem(
    val part: CatalogPart,
    val quantity: Int
)

object PartsCatalogRepository {
    val items = listOf(
        CatalogPart("300-5874", "Automatic Voltage Regulator (AVR) Board", "Cummins", "Electrical", "Regulates excitation field voltage to maintain stable 120/240V or 400V AC output.", 289.50, 1, "faulty AVR, high/low voltage, zero residual volts"),
        CatalogPart("0167-0272", "OEM Spark Plug Double Platinum", "Cummins", "Ignition", "High reliability spark plug designed for standby gas engines.", 15.99, 4, "worn-out spark plug, failure to ignite, engine misfire"),
        CatalogPart("LF16015", "Fleetguard Oil Filter", "Cummins", "Filters", "Full-flow spin-on lube filter with advanced Stratapore synthetic media.", 24.50, 1, "oil filter replacement, clogged oil filter, low oil pressure"),
        CatalogPart("1751ES-12V", "Fuel Cut-Off Solenoid Relay", "Cummins", "Fuel System", "12V DC heavy-duty solenoid engine fuel run-stop actuator valve.", 115.00, 1, "faulty fuel solenoid, engine failure to start, fuel line blocked"),
        CatalogPart("FF5052", "Fleetguard Fuel Filter Element", "Cummins", "Filters", "High-efficiency spin-on micro-glass diesel fuel-water separator.", 18.20, 1, "fuel filter replacement, erratic generator, fuel restriction"),
        CatalogPart("140-3280", "Engine Air Cleaner Element", "Cummins", "Filters", "Pleated paper heavy duty air intake dry cleaner cartridge.", 32.00, 1, "black exhaust smoke, air filter clogged"),
        
        CatalogPart("365-2076", "AVR VR6 Digital Exciter Board", "Caterpillar", "Electrical", "Self-excited digital engine automatic voltage regulator for CAT gensets.", 410.00, 1, "faulty AVR, high/low voltage, voltage unstable"),
        CatalogPart("128-6238", "Industrial Iridium Spark Plug", "Caterpillar", "Ignition", "Extreme lifetime heavy duty spark plug for CAT gas cogeneration units.", 42.50, 6, "worn-out spark plug, engine misfire, failed engine ignition"),
        CatalogPart("1R-1808", "Advanced Efficiency Engine Oil Filter", "Caterpillar", "Filters", "High productivity element designed to trap smaller particles.", 48.00, 1, "oil filter replacement, low oil pressure, scheduled service"),
        CatalogPart("155-4653", "Heavy Fuel Solenoid 12V DC", "Caterpillar", "Fuel System", "Positive action fuel pump cutoff solenoid for diesel injectors run lines.", 185.00, 1, "faulty fuel solenoid, fails to shut down, engine fails to start"),
        CatalogPart("1S-7057", "Valve Cover Silicone Gasket Seal", "Caterpillar", "Gaskets", "Form-pressed high temperature rubber gasket preventing oil leakages.", 34.00, 2, "gasket leak, engine oil weeping, oil spill"),
        CatalogPart("326-4700", "Yellow Spot Fuel Injector Nozzle", "Caterpillar", "Fuel System", "Precision atomizing fuel injection valve for diesel cylinders.", 295.00, 4, "fuel injector wear, engine hunts, erratic rpm"),
        
        CatalogPart("0G8442AA", "Dual-Barrel Mechanical Carburetor", "Generac", "Fuel System", "Standard replacement carburetor assembly for Guardian home standby units.", 169.00, 1, "faulty carburetor, engine hunts, fail to ignite, fuel leaking"),
        CatalogPart("0G0767-A", "Standby System Spark Plug", "Generac", "Ignition", "Generac OEM copper spark core for V-Twin air-cooled line.", 8.50, 2, "worn-out spark plug, failure to ignite, engine run rough"),
        CatalogPart("0E9371A", "Standby Air Filter Element", "Generac", "Filters", "Pleated rectangular panel air filter for Guardian air cooled engines.", 15.90, 1, "clogged air filter, black exhaust smoke"),
        CatalogPart("070185E", "Generac Extended Life Oil Filter", "Generac", "Filters", "Premium spin-on oil filter maximizing engine protection.", 14.50, 1, "oil filter replacement, scheduled oil service"),
        CatalogPart("0D8682", "Solid-State Automatic Voltage Regulator", "Generac", "Electrical", "Automatic voltage regulator AVR for air-cooled standby generator models.", 125.00, 1, "faulty AVR, low AC voltage, zero residual volts"),
        CatalogPart("086729", "12V Heavy Starting Solenoid Relay", "Generac", "Electrical", "Magnetic starter engine relays switch connecting battery high current.", 38.00, 1, "starter clicks, faulty starter solenoid, no crank"),
        
        CatalogPart("16100-Z0D-D03", "Honda OEM Carburetor Assembly", "Honda Portable", "Fuel System", "Complete manual/auto-choke carburetor kit for GX / EU fuel engines.", 74.00, 1, "faulty carburetor, engine surging, fuel leaking, wont run"),
        CatalogPart("98079-56846", "NGK BPR6ES High Grade Spark Plug", "Honda Portable", "Ignition", "Standard spark plug core with copper core electrode ground.", 5.20, 1, "worn-out spark plug, hard start, engine engine misses"),
        CatalogPart("17211-ZB2-000", "Dual-Element Air Cleaner Pad", "Honda Portable", "Filters", "Double layer sponge & paper engine block intake air air filter.", 12.00, 1, "symptom air choke, dirty air filter, rough idle"),
        CatalogPart("28400-ZH8-023YA", "Manual Recoil Pulley Starter", "Honda Portable", "Mechanical", "Hand pull recoil rope rewind starting spring housing cover.", 39.00, 1, "broken recoil starter, rope snapped, pull starter stuck"),
        CatalogPart("30500-ZE1-073", "Ignition Coil Assembly Module", "Honda Portable", "Ignition", "High tension transformer sending high volts to spark plugs.", 45.00, 1, "no spark, engine failure to ignite, faulty coil"),
        CatalogPart("16950-ZB4-015", "Gravity Fuel Cutoff Petcock Tap", "Honda Portable", "Fuel System", "Three way manual on/off/reserve line valve.", 16.50, 1, "fuel valve leaking, fuel block, cracked petcock"),
        
        CatalogPart("GM89446", "Kohler AVR Voltage Regulator", "SDMO / Kohler", "Electrical", "Stabilizes dynamic generator rotor field current levels.", 155.00, 1, "faulty AVR, unstable hz or volts, no excitation"),
        CatalogPart("24-853-25-S", "Kohler Overhaul Carburetor Kit", "SDMO / Kohler", "Fuel System", "Multi-chamber premium carburetor assembly for command engines.", 118.00, 1, "faulty carburetor, engine hunts, surging hz"),
        CatalogPart("52-050-02-S", "Kohler Engine Long Oil Filter", "SDMO / Kohler", "Filters", "Spin on filter element with 20 micron capture efficiency.", 15.50, 1, "oil filter replacement, low oil pressure"),
        CatalogPart("24-393-16-S", "Mechanical Vacuum Fuel Pump Unit", "SDMO / Kohler", "Fuel System", "Diaphragm style pressure fuel suction pump.", 42.00, 1, "fuel pump weak, engine starves, loss of power"),
        
        CatalogPart("2654407", "Perkins Oil Filter Element", "Perkins / Wilson", "Filters", "Full flow lubrication filter with spin-on canister seal.", 29.90, 1, "oil filter replacement, scheduled diesel service"),
        CatalogPart("2645A030", "Diesel High Pressure Injector Nozzle", "Perkins / Wilson", "Fuel System", "Mechanical multi-hole diesel fuel injector nozzle.", 195.00, 3, "faulty fuel injector, black exhaust, power loss"),
        CatalogPart("ULPK0038", "Mechanical Fuel Lift Pump Feed", "Perkins / Wilson", "Fuel System", "Camshaft-driven rotary fuel lifting supply pump.", 88.00, 1, "faulty fuel pump, air in system, fails to prime"),
        CatalogPart("2614B653", "High Tension Rubber V-Belt", "Perkins / Wilson", "Mechanical", "Premium heavy dynamic heat-resistant cooling fan belt.", 25.00, 1, "fan belt squealing, fan belt snapped, overheating"),
        
        CatalogPart("21134777", "Volvo Penta Direct Lift Feed Pump", "Volvo Penta", "Fuel System", "Manual primer-lever equipped diesel delivery fuel pump.", 145.00, 1, "priming failure, faulty fuel lift pump, engine starves"),
        CatalogPart("477556", "Dual-Stage Oil Filter Element Set", "Volvo Penta", "Filters", "Includes full bypass and fine bypass filters for Volvo heavy engines.", 64.00, 2, "oil filter change, low oil pressure gallery warning"),
        CatalogPart("21407335", "Volvo Multi-Rib Fan Water Belt", "Volvo Penta", "Mechanical", "Auxiliary driver alternator and coolant impeller belt.", 55.00, 1, "snapped belt, battery not charging, overheating coolant"),
        CatalogPart("20513340", "Coolant Head Temperature Switch", "Volvo Penta", "Electrical", "NTC resistance sensor thread for monitoring cylinder head heat.", 62.00, 1, "coolant temp reading zero, faulty temperature sensor, heating alarm")
    )
}
