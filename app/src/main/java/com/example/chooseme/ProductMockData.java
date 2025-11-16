package com.example.chooseme;

import java.util.ArrayList;
import java.util.List;

public class ProductMockData {

    public static List<Product> getProducts(String category) {
        List<Product> products = new ArrayList<>();

        // Mock data for each category
        switch (category) {
            case "Pizza":
                products.add(new Product("Margherita", "Classic Margherita with fresh tomatoes and basil", 9.99, R.drawable.pizza,1,null));
                products.add(new Product("Pepperoni", "Pepperoni pizza with extra cheese", 11.99, R.drawable.pizza,1,null));
                products.add(new Product("BBQ Chicken", "BBQ chicken pizza with onions and cilantro", 12.99, R.drawable.pizza,1,null));
                products.add(new Product("Hawaiian", "Hawaiian pizza with ham and pineapple", 10.99, R.drawable.pizza,1,null));
                products.add(new Product("Veggie", "Vegetarian pizza with bell peppers, onions, and olives", 8.99, R.drawable.pizza,1,null));
                break;
            case "Burgers":
                products.add(new Product("Cheeseburger", "Juicy cheeseburger with lettuce and tomato", 7.99, R.drawable.burger,1,null));
                products.add(new Product("Bacon Burger", "Burger with crispy bacon and cheddar cheese", 8.99, R.drawable.burger,1,null));
                products.add(new Product("Veggie Burger", "Vegetarian burger with avocado and sprouts", 7.49, R.drawable.burger,1,null));
                products.add(new Product("Chicken Burger", "Grilled chicken burger with spicy mayo", 8.49, R.drawable.burger,1,null));
                products.add(new Product("Double Cheeseburger", "Double patty cheeseburger with extra cheese", 10.99, R.drawable.burger,1,null));
                break;
            case "Sushi":
                products.add(new Product("California Roll", "Classic California roll with crab and avocado", 6.99, R.drawable.sushi,1,null));
                products.add(new Product("Spicy Tuna Roll", "Spicy tuna roll with sriracha sauce", 7.99, R.drawable.sushi,1,null));
                products.add(new Product("Dragon Roll", "Dragon roll with eel and cucumber", 9.99, R.drawable.sushi,1,null));
                products.add(new Product("Tempura Roll", "Shrimp tempura roll with avocado", 8.99, R.drawable.sushi,1,null));
                products.add(new Product("Rainbow Roll", "Rainbow roll with assorted fish and avocado", 10.99, R.drawable.sushi,1,null));
                break;
            case "Desserts":
                products.add(new Product("Chocolate Cake", "Rich chocolate cake with a molten center", 5.99, R.drawable.dessert,1,null));
                products.add(new Product("Ice Cream", "Vanilla ice cream with chocolate syrup", 3.99, R.drawable.dessert,1,null));
                products.add(new Product("Brownie", "Fudge brownie with walnuts", 4.49, R.drawable.dessert,1,null));
                products.add(new Product("Cheesecake", "New York style cheesecake with a graham cracker crust", 6.49, R.drawable.dessert,1,null));
                products.add(new Product("Apple Pie", "Classic apple pie with a flaky crust", 5.49, R.drawable.dessert,1,null));
                break;
            case "Drinks":
                products.add(new Product("Coke", "Classic Coca-Cola", 1.99, R.drawable.drink,1,null));
                products.add(new Product("Lemonade", "Freshly squeezed lemonade", 2.49, R.drawable.drink,1,null));
                products.add(new Product("Orange Juice", "Freshly squeezed orange juice", 2.99, R.drawable.drink,1,null));
                products.add(new Product("Coffee", "Hot brewed coffee", 1.99, R.drawable.drink,1,null));
                products.add(new Product("Tea", "Freshly brewed tea", 1.49, R.drawable.drink,1,null));
                break;
            case "Salads":
                products.add(new Product("Caesar Salad", "Caesar salad with romaine lettuce and croutons", 7.49, R.drawable.salad,1,null));
                products.add(new Product("Greek Salad", "Greek salad with feta cheese and olives", 6.99, R.drawable.salad,1,null));
                products.add(new Product("Cobb Salad", "Cobb salad with bacon, avocado, and blue cheese", 8.99, R.drawable.salad,1,null));
                products.add(new Product("Garden Salad", "Fresh garden salad with mixed greens and veggies", 5.99, R.drawable.salad,1,null));
                products.add(new Product("Fruit Salad", "Seasonal fruit salad with a honey-lime dressing", 6.49, R.drawable.salad,1,null));
                break;
            // Add cases for other categories
        }

        return products;
    }
}
