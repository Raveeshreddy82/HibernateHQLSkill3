package com.klu.HibernateHQLSkill3;


import java.util.List;

import org.hibernate.*;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.Query;

import com.klu.entity.ProductEntity;

public class App {

    public static void main(String[] args) {

        SessionFactory factory =
                new Configuration().configure().buildSessionFactory();

        Session session = factory.openSession();
        Transaction tx = session.beginTransaction();

        // Insert Records
        session.save(new ProductEntity("Laptop", "Electronics", 60000, 10));
        session.save(new ProductEntity("Mouse", "Electronics", 800, 50));
        session.save(new ProductEntity("Keyboard", "Electronics", 1500, 30));
        session.save(new ProductEntity("Chair", "Furniture", 3000, 15));
        session.save(new ProductEntity("Table", "Furniture", 7000, 5));
        session.save(new ProductEntity("Bottle", "Kitchen", 500, 0));

        tx.commit();

        // SORT BY PRICE ASC
        System.out.println("Price Ascending:");
        session.createQuery(
                "FROM ProductEntity p ORDER BY p.price ASC",
                ProductEntity.class).list().forEach(System.out::println);

        // SORT BY PRICE DESC
        System.out.println("\nPrice Descending:");
        session.createQuery(
                "FROM ProductEntity p ORDER BY p.price DESC",
                ProductEntity.class).list().forEach(System.out::println);

        // SORT BY QUANTITY
        System.out.println("\nQuantity Descending:");
        session.createQuery(
                "FROM ProductEntity p ORDER BY p.quantity DESC",
                ProductEntity.class).list().forEach(System.out::println);

        // PAGINATION
        System.out.println("\nFirst 3 Products:");
        Query<ProductEntity> q = session.createQuery(
                "FROM ProductEntity", ProductEntity.class);
        q.setFirstResult(0);
        q.setMaxResults(3);
        q.list().forEach(System.out::println);

        System.out.println("\nNext 3 Products:");
        q.setFirstResult(3);
        q.setMaxResults(3);
        q.list().forEach(System.out::println);

        // AGGREGATES
        Long total = session.createQuery(
                "SELECT COUNT(p) FROM ProductEntity p",
                Long.class).uniqueResult();
        System.out.println("\nTotal Products = " + total);

        Long available = session.createQuery(
                "SELECT COUNT(p) FROM ProductEntity p WHERE p.quantity > 0",
                Long.class).uniqueResult();
        System.out.println("Available Products = " + available);

        Object[] price = session.createQuery(
                "SELECT MIN(p.price), MAX(p.price) FROM ProductEntity p",
                Object[].class).uniqueResult();
        System.out.println("Min Price = " + price[0]);
        System.out.println("Max Price = " + price[1]);

        // GROUP BY
        System.out.println("\nProducts Grouped by Description:");
        List<Object[]> group = session.createQuery(
                "SELECT p.description, COUNT(p) FROM ProductEntity p GROUP BY p.description"
        ).list();

        for (Object[] obj : group) {
            System.out.println(obj[0] + " : " + obj[1]);
        }

        // WHERE + LIKE
        System.out.println("\nPrice Between 1000 and 10000:");
        session.createQuery(
                "FROM ProductEntity p WHERE p.price BETWEEN 1000 AND 10000",
                ProductEntity.class).list().forEach(System.out::println);

        System.out.println("\nNames Starting with 'L':");
        session.createQuery(
                "FROM ProductEntity p WHERE p.name LIKE 'L%'",
                ProductEntity.class).list().forEach(System.out::println);

        session.close();
        factory.close();
    }
}
