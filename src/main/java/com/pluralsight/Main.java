package com.pluralsight;

import org.apache.commons.dbcp2.*;

import java.sql.*;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        if (args.length != 2) {
            System.out.println("This application needs a Username and Password too run!");
            System.exit(1);
        }

        String username = args[0];
        String password = args[1];

        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter the last name: ");
        String lastNameToSearch = scanner.nextLine();

        BasicDataSource dataSource = new BasicDataSource();

        dataSource.setUrl("jdbc:mysql://localhost:3306/sakila");
        dataSource.setUsername(username);
        dataSource.setPassword(password);

        displayActors(lastNameToSearch, dataSource);

        System.out.println("What is the first name of the actor: ");
        String firstNameToSearch = scanner.nextLine();

        displayMovies(firstNameToSearch, dataSource, lastNameToSearch);
    }

    private static void displayActors(String lastNameToSearch, BasicDataSource dataSource){

        try(Connection connection = dataSource.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(
                    """
                            SELECT first_name, last_name
                            FROM sakila.actor
                            where last_name LIKE ?
                            order by first_name;
                            """
            )){
            preparedStatement.setString(1, lastNameToSearch);

            try (ResultSet results = preparedStatement.executeQuery()) {
                while (results.next()) {
                    String firstName = results.getString("first_name");
                    String lastName = results.getString("last_name");

                    System.out.println("FirstName: " + firstName);
                    System.out.println("LastName: " + lastName);
                    System.out.println("===============================================");

                }
            }

        } catch (Exception ex) {
            System.out.println("An error has occurred!");
            ex.printStackTrace();
        }
    }

    private static void displayMovies(String firstNameToSearch, BasicDataSource dataSource, String lastNameToSearch){
        try(Connection connection = dataSource.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(
                    """
                            SELECT f.title
                            FROM actor a
                            join film_actor fa on a.actor_id = fa.actor_id
                            join film f on fa.film_id = f.film_id
                            where last_name like ?
                            and first_name like ?;
                            """
            )){
            preparedStatement.setString(1, lastNameToSearch);
            preparedStatement.setString(2, firstNameToSearch);

            try (ResultSet results = preparedStatement.executeQuery()) {
                while (results.next()) {
                    String movieTitle = results.getString("title");

                    System.out.println("Movie Title: " + movieTitle);
                    System.out.println("===============================================");

                }
            }

        }catch (Exception ex) {
            System.out.println("An error has occurred!");
            ex.printStackTrace();
        }
    }
}
