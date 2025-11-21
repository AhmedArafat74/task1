Feature: Amazon Shopping

  Scenario: Add car accessories to cart
    Given I open Amazon homepage
    When I search for "car accessories"
    And I select the first item
    And I add the item to the cart
    Then I should see the item in the cart