# Supermarket Package

This package contains the core domain model and business logic for a supermarket receipt system.

## Overview

The supermarket system manages a catalog of products with different pricing units (per item or per kilo), calculates shopping cart totals, and applies various special offers and discounts.

## Key Components

- **Product**: Represents a product in the catalog with a name and unit type (KILO or EACH)
- **ShoppingCart**: Manages items added by customers and calculates quantities
- **Teller**: Processes shopping carts and generates receipts with applied discounts
- **Receipt**: Contains the final list of items, discounts, and total price
- **SupermarketCatalog**: Interface for product pricing information
- **SpecialOfferType**: Enumeration of available discount types (percentage, multi-buy, etc.)

## Special Offers

The system supports various special offer types:
- Percentage discounts (e.g., 10% off)
- Multi-buy offers (e.g., 3 for 2, 2 for amount, 5 for amount)

## Usage

Customers add products to a shopping cart, and the teller processes the cart to generate a receipt with all applicable discounts applied.

## Refactoring Guide

### Step 1: Write Tests First
- Create comprehensive test cases covering all special offer types
- Test edge cases (zero quantities, multiple offers, etc.)
- Aim for high code coverage to enable safe refactoring

### Step 2: Identify Code Smells
- Look for long methods with multiple responsibilities
- Find methods that access data from other classes excessively
- Spot duplicated logic patterns
- Notice complex conditional statements

### Step 3: Start Small Refactorings
- Extract methods to break down long methods
- Improve variable and method names for clarity
- Remove code duplication where you find it

### Step 4: Address Design Issues
- Move methods to classes where they logically belong
- Consider replacing conditional logic with polymorphism
- Apply design patterns where appropriate (e.g., Strategy pattern)

### Step 5: Verify and Iterate
- Run tests after each refactoring step
- Ensure behavior remains unchanged
- Continue improving until code is clean and maintainable

### Step 6: Add New Features
- Once code is clean, implement new features (bundles, HTML receipts)
- New features should be easier to add after refactoring

