package com.example.evaniauts.network;

public class ApiURL {

    private static final String BASE_URL = "http://10.84.224.44/food_api/";

    public static final String REGISTER = BASE_URL + "register.php";
    public static final String LOGIN = BASE_URL + "login.php";
    public static final String PRODUCTS = BASE_URL + "get_products.php";
    public static final String ADD_TO_CART = BASE_URL + "add_to_cart.php";
    public static final String GET_CART = BASE_URL + "get_cart.php";
    public static final String DELETE_CART = BASE_URL + "delete_cart.php";
    public static final String CHECKOUT = BASE_URL + "checkout.php";

}
