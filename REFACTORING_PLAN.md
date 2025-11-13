# Supermarket Receipt Refactoring Plan

## Overview
This document outlines a comprehensive step-by-step refactoring plan for the Supermarket Receipt application. The refactoring focuses on improving code quality, maintainability, testability, and preparing for new features (bundles and HTML receipts).

## Current Code Smells Identified

1. **Long Method**: `ShoppingCart.handleOffers()` contains complex nested conditionals
2. **Feature Envy**: `ShoppingCart` knows too much about offer calculation details
3. **Primitive Obsession**: Using enums with if/else chains instead of polymorphism
4. **Data Clumps**: Duplicate data structures (`items` list and `productQuantities` map)
5. **Encapsulation Violation**: `Offer` class has public fields
6. **Inconsistent API**: `Receipt.getDiscounts()` returns mutable list vs `getItems()` returns unmodifiable
7. **Magic Numbers**: Hard-coded values (2, 3, 5, 100.0) scattered throughout
8. **Missing Validation**: No null checks or input validation
9. **Insufficient Test Coverage**: Only one test exists

---

## Phase 1: Establish Test Coverage Foundation

### Step 1.1: Create Comprehensive Unit Tests for Existing Functionality
**Why**: Tests provide a safety net for refactoring. We need to ensure all existing behavior is preserved.

**Actions**:
1. Create `TellerTest.java` with tests for:
   - Basic checkout without offers
   - Checkout with single product
   - Checkout with multiple products
   - Checkout with products that have no offers

2. Create `ShoppingCartTest.java` with tests for:
   - Adding single item
   - Adding item with quantity
   - Adding same product multiple times (should accumulate)
   - Getting items (should return unmodifiable list)
   - Getting product quantities (should return unmodifiable map)

3. Create `OfferCalculationTest.java` with tests for each offer type:
   - **THREE_FOR_TWO**: 
     - Test with exactly 3 items
     - Test with 6 items (should apply twice)
     - Test with 4 items (3 discounted + 1 regular)
     - Test with 2 items (no discount)
   - **TEN_PERCENT_DISCOUNT**:
     - Test with 10% discount
     - Test with 20% discount
     - Test with fractional quantities
   - **TWO_FOR_AMOUNT**:
     - Test with exactly 2 items
     - Test with 3 items (2 discounted + 1 regular)
     - Test with 4 items (should apply twice)
   - **FIVE_FOR_AMOUNT**:
     - Test with exactly 5 items
     - Test with 6 items (5 discounted + 1 regular)
     - Test with 10 items (should apply twice)
     - Test with 4 items (no discount)

4. Create `ReceiptTest.java` with tests for:
   - Adding products
   - Adding discounts
   - Calculating total price
   - Getting items (should return unmodifiable list)
   - Getting discounts (should return unmodifiable list)

5. Create `ReceiptPrinterTest.java` with tests for:
   - Printing receipt with single item
   - Printing receipt with multiple items
   - Printing receipt with discounts
   - Printing receipt with fractional quantities (kilos)
   - Printing receipt with whole quantities (each)
   - Testing column width formatting

**Expected Outcome**: High test coverage (>90%) for all existing functionality, giving confidence for refactoring.

---

## Phase 2: Fix Encapsulation and API Consistency

### Step 2.1: Encapsulate Offer Fields
**Why**: Public fields violate encapsulation and make the code harder to maintain. Getters provide controlled access.

**Actions**:
1. Make `Offer.offerType` and `Offer.argument` private
2. Add getter methods: `getOfferType()` and `getArgument()`
3. Update all usages in `ShoppingCart.handleOffers()` to use getters
4. Run tests to ensure nothing breaks

**Expected Outcome**: `Offer` class properly encapsulates its data.

### Step 2.2: Make Receipt.getDiscounts() Return Unmodifiable List
**Why**: Consistency with `getItems()` method and prevents external modification of internal state.

**Actions**:
1. Change `Receipt.getDiscounts()` to return `Collections.unmodifiableList(discounts)`
2. Update test that checks discounts to work with unmodifiable list
3. Run all tests

**Expected Outcome**: Consistent API across `Receipt` class.

---

## Phase 3: Extract Discount Calculation Logic

### Step 3.1: Create DiscountCalculator Interface
**Why**: Using Strategy pattern will eliminate the long if/else chain and make the code extensible for new offer types.

**Actions**:
1. Create `DiscountCalculator` interface:
   ```java
   public interface DiscountCalculator {
       Discount calculate(Product product, double quantity, double unitPrice, Offer offer);
   }
   ```

2. Create implementation classes:
   - `ThreeForTwoCalculator` - handles THREE_FOR_TWO offers
   - `TenPercentDiscountCalculator` - handles TEN_PERCENT_DISCOUNT offers
   - `TwoForAmountCalculator` - handles TWO_FOR_AMOUNT offers
   - `FiveForAmountCalculator` - handles FIVE_FOR_AMOUNT offers

3. Each calculator should:
   - Validate if discount applies (e.g., quantity >= threshold)
   - Calculate discount amount
   - Return `Discount` object or `null` if no discount applies

4. Create `DiscountCalculatorFactory` to map `SpecialOfferType` to appropriate calculator

**Expected Outcome**: Each discount type has its own calculator class, eliminating the complex conditional logic.

### Step 3.2: Refactor ShoppingCart.handleOffers() to Use Calculators
**Why**: Simplifies the method and removes feature envy.

**Actions**:
1. Inject `DiscountCalculatorFactory` into `ShoppingCart` (or pass as parameter)
2. Refactor `handleOffers()` to:
   - Iterate through products
   - Get calculator from factory
   - Call calculator if offer exists
   - Add discount to receipt if calculated
3. Write tests for each calculator independently
4. Run all tests

**Expected Outcome**: `handleOffers()` becomes a simple delegation method, much easier to read and maintain.

---

## Phase 4: Improve ShoppingCart Data Management

### Step 4.1: Eliminate Duplicate Data Structures
**Why**: Having both `items` list and `productQuantities` map creates risk of inconsistency and violates DRY principle.

**Actions**:
1. Analyze usage of both data structures:
   - `items` is used by `getItems()` 
   - `productQuantities` is used by `handleOffers()` and `productQuantities()`
2. Option A: Keep `productQuantities` map as source of truth, derive `items` list when needed
3. Option B: Keep `items` list as source of truth, derive `productQuantities` map when needed
4. **Recommendation**: Option B - keep list as source of truth since it preserves order and individual entries
5. Create helper method `getProductQuantities()` that builds map from list
6. Update `addItemQuantity()` to only maintain the list
7. Update `handleOffers()` to use derived map
8. Run all tests

**Expected Outcome**: Single source of truth, eliminating potential inconsistencies.

---

## Phase 5: Extract Constants and Remove Magic Numbers

### Step 5.1: Extract Magic Numbers to Named Constants
**Why**: Magic numbers make code harder to understand and maintain. Named constants improve readability.

**Actions**:
1. In `ThreeForTwoCalculator`: Extract `3` and `2` as constants `THREE_FOR_TWO_QUANTITY` and `THREE_FOR_TWO_PAY_FOR`
2. In `TwoForAmountCalculator`: Extract `2` as constant `TWO_FOR_AMOUNT_QUANTITY`
3. In `FiveForAmountCalculator`: Extract `5` as constant `FIVE_FOR_AMOUNT_QUANTITY`
4. In `TenPercentDiscountCalculator`: Extract `100.0` as constant `PERCENTAGE_DIVISOR`
5. Consider creating a `DiscountConstants` class if constants are shared
6. Run all tests

**Expected Outcome**: Code is more readable and maintainable.

---

## Phase 6: Add Input Validation

### Step 6.1: Add Validation to Key Classes
**Why**: Prevents runtime errors and makes bugs easier to catch early.

**Actions**:
1. Add validation to `ShoppingCart.addItemQuantity()`:
   - Check `product` is not null
   - Check `quantity > 0`
   - Throw `IllegalArgumentException` with descriptive message if invalid

2. Add validation to `Teller.addSpecialOffer()`:
   - Check `product` is not null
   - Check `offerType` is not null
   - Check `argument > 0` for amount-based offers
   - Check `argument > 0 && argument <= 100` for percentage offers

3. Add validation to `Receipt.addProduct()`:
   - Check `product` is not null
   - Check `quantity > 0`
   - Check `price >= 0`
   - Check `totalPrice >= 0`

4. Add validation to `Receipt.addDiscount()`:
   - Check `discount` is not null

5. Create tests for validation scenarios:
   - Test null product
   - Test negative quantity
   - Test zero quantity
   - Test negative price
   - Test invalid percentage (>100%)

**Expected Outcome**: Robust code that fails fast with clear error messages.

---

## Phase 7: Improve Naming and Code Clarity

### Step 7.1: Improve Method and Variable Names
**Why**: Better names improve code readability and reduce cognitive load.

**Actions**:
1. Rename `Teller.checksOutArticlesFrom()` to `checkout()` or `processCart()`
2. Rename `ShoppingCart.handleOffers()` to `applyOffers()` or `calculateDiscounts()`
3. Rename `ProductQuantity` constructor parameter from `weight` to `quantity` (fixes misleading name)
4. Consider renaming `Teller` to `Cashier` or `CheckoutService` if it better reflects domain
5. Review all variable names for clarity
6. Run all tests after each rename

**Expected Outcome**: Code is self-documenting and easier to understand.

---

## Phase 8: Prepare for New Features

### Step 8.1: Refactor ReceiptPrinter for Multiple Formats
**Why**: Need to support both text and HTML receipts without code duplication.

**Actions**:
1. Create `ReceiptFormatter` interface:
   ```java
   public interface ReceiptFormatter {
       String format(Receipt receipt);
   }
   ```

2. Extract formatting logic from `ReceiptPrinter`:
   - Create `ReceiptItemFormatter` interface for formatting items
   - Create `DiscountFormatter` interface for formatting discounts
   - Create `TotalFormatter` interface for formatting total

3. Create `TextReceiptFormatter` implementing `ReceiptFormatter`:
   - Move current `ReceiptPrinter` logic here
   - Keep `ReceiptPrinter` as a facade/wrapper for backward compatibility

4. Create `ReceiptFormatterFactory` to create appropriate formatter

5. Write tests for `TextReceiptFormatter` (extract from `ReceiptPrinterTest`)

**Expected Outcome**: Foundation for adding HTML formatter without duplicating logic.

### Step 8.2: Create Offer Strategy Hierarchy for Extensibility
**Why**: Current calculator approach works, but we can make it more extensible for bundle offers.

**Actions**:
1. Consider if current `DiscountCalculator` approach needs adjustment for bundles
2. Bundles need to check multiple products, so we might need:
   - `SingleProductOfferCalculator` (current calculators)
   - `MultiProductOfferCalculator` (for bundles)
3. Create base class or interface hierarchy if needed
4. Document extension points for bundle feature

**Expected Outcome**: Architecture ready for bundle feature implementation.

---

## Phase 9: Final Cleanup and Documentation

### Step 9.1: Code Review and Final Refinements
**Why**: Ensure code quality and consistency.

**Actions**:
1. Review all classes for:
   - Consistent code style
   - Proper use of `final` for immutable fields
   - No wildcard imports
   - Proper logging (if needed) instead of System.out.println
2. Check for any remaining code smells
3. Ensure all tests pass
4. Run code coverage tool and ensure >90% coverage

**Expected Outcome**: Clean, maintainable codebase.

### Step 9.2: Add JavaDoc Documentation
**Why**: Documentation helps future maintainers understand the code.

**Actions**:
1. Add JavaDoc to all public classes and methods
2. Document:
   - Purpose of each class
   - Parameters and return values
   - Any important behavior or constraints
   - Examples where helpful
3. Document the discount calculation formulas

**Expected Outcome**: Well-documented codebase.

---

## Testing Strategy Summary

### Unit Tests to Create:

1. **TellerTest**
   - `testCheckoutWithoutOffers()`
   - `testCheckoutWithSingleProduct()`
   - `testCheckoutWithMultipleProducts()`
   - `testCheckoutWithProductsWithoutOffers()`
   - `testAddSpecialOffer()`

2. **ShoppingCartTest**
   - `testAddSingleItem()`
   - `testAddItemWithQuantity()`
   - `testAddSameProductMultipleTimes()`
   - `testGetItemsReturnsUnmodifiableList()`
   - `testGetProductQuantitiesReturnsUnmodifiableMap()`
   - `testAddItemQuantityWithNullProduct()`
   - `testAddItemQuantityWithNegativeQuantity()`
   - `testAddItemQuantityWithZeroQuantity()`

3. **OfferCalculationTest** (or separate test classes per calculator)
   - `ThreeForTwoCalculatorTest`:
     - `testCalculateWithExactlyThreeItems()`
     - `testCalculateWithSixItems()`
     - `testCalculateWithFourItems()`
     - `testCalculateWithTwoItems()`
     - `testCalculateWithZeroItems()`
   - `TenPercentDiscountCalculatorTest`:
     - `testCalculateWithTenPercent()`
     - `testCalculateWithTwentyPercent()`
     - `testCalculateWithFractionalQuantity()`
     - `testCalculateWithZeroQuantity()`
   - `TwoForAmountCalculatorTest`:
     - `testCalculateWithExactlyTwoItems()`
     - `testCalculateWithThreeItems()`
     - `testCalculateWithFourItems()`
     - `testCalculateWithOneItem()`
   - `FiveForAmountCalculatorTest`:
     - `testCalculateWithExactlyFiveItems()`
     - `testCalculateWithSixItems()`
     - `testCalculateWithTenItems()`
     - `testCalculateWithFourItems()`

4. **ReceiptTest**
   - `testAddProduct()`
   - `testAddDiscount()`
   - `testGetTotalPrice()`
   - `testGetTotalPriceWithDiscounts()`
   - `testGetItemsReturnsUnmodifiableList()`
   - `testGetDiscountsReturnsUnmodifiableList()`
   - `testAddProductWithNullProduct()`
   - `testAddProductWithNegativeQuantity()`
   - `testAddDiscountWithNullDiscount()`

5. **ReceiptPrinterTest** / **TextReceiptFormatterTest**
   - `testPrintReceiptWithSingleItem()`
   - `testPrintReceiptWithMultipleItems()`
   - `testPrintReceiptWithDiscounts()`
   - `testPrintReceiptWithFractionalQuantities()`
   - `testPrintReceiptWithWholeQuantities()`
   - `testColumnWidthFormatting()`
   - `testPriceFormatting()`
   - `testQuantityFormatting()`

6. **Integration Tests**
   - `SupermarketIntegrationTest`:
     - `testCompleteCheckoutScenario()`
     - `testMultipleOffersOnDifferentProducts()`
     - `testMultipleOffersOnSameProduct()`

### Test Coverage Goals:
- **Line Coverage**: >90%
- **Branch Coverage**: >85%
- **Mutation Testing**: Use PIT or similar to verify test quality

---

## Refactoring Order Rationale

1. **Tests First**: Establish safety net before making changes
2. **Encapsulation**: Quick wins that improve code quality without major restructuring
3. **Extract Logic**: Core refactoring that eliminates biggest code smell (long method)
4. **Data Management**: Clean up data structures before adding complexity
5. **Constants**: Improve readability
6. **Validation**: Add robustness
7. **Naming**: Improve clarity
8. **Feature Prep**: Set up architecture for new features
9. **Cleanup**: Final polish

---

## Risk Mitigation

- **After each step**: Run all tests to ensure nothing breaks
- **Small incremental changes**: Each refactoring should be small and testable
- **Version control**: Commit after each successful phase
- **Code review**: Review changes before moving to next phase
- **Rollback plan**: Keep previous working version available

---

## Success Criteria

- [ ] All existing tests pass
- [ ] Test coverage >90%
- [ ] No code smells remain (verified by static analysis)
- [ ] Code is readable and maintainable
- [ ] Architecture supports new features (bundles, HTML receipts)
- [ ] All public APIs are properly documented
- [ ] Input validation prevents invalid states
- [ ] Code follows clean code principles

---

## Estimated Effort

- **Phase 1 (Tests)**: 4-6 hours
- **Phase 2 (Encapsulation)**: 1 hour
- **Phase 3 (Extract Logic)**: 3-4 hours
- **Phase 4 (Data Management)**: 2 hours
- **Phase 5 (Constants)**: 1 hour
- **Phase 6 (Validation)**: 2 hours
- **Phase 7 (Naming)**: 1 hour
- **Phase 8 (Feature Prep)**: 3-4 hours
- **Phase 9 (Cleanup)**: 2 hours

**Total**: ~19-23 hours

---

## Notes

- This plan prioritizes incremental improvements over big-bang refactoring
- Each phase builds on the previous one
- Tests are written first to enable safe refactoring
- The plan prepares for future features while improving current code
- All changes maintain backward compatibility where possible

