package com.customer;

import java.util.List;
import java.util.Scanner;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.Query;

public class App {

    static SessionFactory factory;

    public static void main(String[] args) {

        // Step 1: Create SessionFactory
        factory = new Configuration()
                .configure("hibernate.cfg.xml")
                .buildSessionFactory();

        Scanner sc = new Scanner(System.in);

        // Step 2: Menu loop
        while (true) {
            System.out.println("\n===== CUSTOMER MANAGEMENT SYSTEM =====");
            System.out.println("1. Add Customer");
            System.out.println("2. View Customers");
            System.out.println("3. Update Customer");
            System.out.println("4. Delete Customer");
            System.out.println("5. Search Customer by ID");
            System.out.println("6. Exit");
            System.out.print("Enter choice: ");

            int choice = sc.nextInt();
            sc.nextLine(); // clear buffer

            switch (choice) {

                case 1:
                    addCustomer(sc);
                    break;

                case 2:
                    viewCustomers();
                    break;

                case 3:
                    updateCustomer(sc);
                    break;

                case 4:
                    deleteCustomer(sc);
                    break;

                case 5:
                    searchCustomer(sc);
                    break;

                case 6:
                    factory.close();
                    sc.close();
                    System.out.println("Program exited successfully.");
                    return;

                default:
                    System.out.println("Invalid choice! Try again.");
            }
        }
    }

    // ================= ADD CUSTOMER =================
    static void addCustomer(Scanner sc) {
        Session session = factory.openSession();
        Transaction tx = null;

        try {
            System.out.print("Enter name: ");
            String name = sc.nextLine();

            System.out.print("Enter email: ");
            String email = sc.nextLine();

            System.out.print("Enter phone: ");
            String phone = sc.nextLine();

            if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                System.out.println("Input cannot be empty!");
                return;
            }

            Customer customer = new Customer(name, email, phone);

            tx = session.beginTransaction();
            session.save(customer);
            tx.commit();

            System.out.println("Customer added successfully!");

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.out.println("Error while adding customer.");
        } finally {
            session.close();
        }
    }

    // ================= VIEW CUSTOMERS =================
    static void viewCustomers() {
        Session session = factory.openSession();

        try {
            Query<Customer> query =
                    session.createQuery("from Customer", Customer.class);

            List<Customer> customers = query.list();

            System.out.println("\n--- Customer List ---");
            for (Customer c : customers) {
                System.out.println(
                        c.getId() + " | " +
                        c.getName() + " | " +
                        c.getEmail() + " | " +
                        c.getPhone()
                );
            }
        } finally {
            session.close();
        }
    }

    // ================= UPDATE CUSTOMER =================
    static void updateCustomer(Scanner sc) {
        Session session = factory.openSession();
        Transaction tx = null;

        try {
            System.out.print("Enter customer ID to update: ");
            int id = sc.nextInt();
            sc.nextLine();

            Customer customer = session.get(Customer.class, id);

            if (customer == null) {
                System.out.println("Customer not found!");
                return;
            }

            System.out.print("Enter new name: ");
            customer.setName(sc.nextLine());

            System.out.print("Enter new email: ");
            customer.setEmail(sc.nextLine());

            System.out.print("Enter new phone: ");
            customer.setPhone(sc.nextLine());

            tx = session.beginTransaction();
            session.update(customer);
            tx.commit();

            System.out.println("Customer updated successfully!");

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.out.println("Error while updating customer.");
        } finally {
            session.close();
        }
    }

    // ================= DELETE CUSTOMER =================
    static void deleteCustomer(Scanner sc) {
        Session session = factory.openSession();
        Transaction tx = null;

        try {
            System.out.print("Enter customer ID to delete: ");
            int id = sc.nextInt();

            Customer customer = session.get(Customer.class, id);

            if (customer == null) {
                System.out.println("Customer not found!");
                return;
            }

            tx = session.beginTransaction();
            session.delete(customer);
            tx.commit();

            System.out.println("Customer deleted successfully!");

        } finally {
            session.close();
        }
    }

    // ================= SEARCH CUSTOMER =================
    static void searchCustomer(Scanner sc) {
        Session session = factory.openSession();

        System.out.print("Enter customer ID to search: ");
        int id = sc.nextInt();

        Customer customer = session.get(Customer.class, id);

        if (customer != null) {
            System.out.println(
                    customer.getId() + " | " +
                    customer.getName() + " | " +
                    customer.getEmail() + " | " +
                    customer.getPhone()
            );
        } else {
            System.out.println("Customer not found!");
        }

        session.close();
    }
}
