public import java.io.*;
import java.util.*;

class Book implements Comparable<Book> {
    int bookId;
    String title;
    String author;
    String category;
    boolean isIssued;

    public Book(int bookId, String title, String author, String category) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.category = category;
        this.isIssued = false;
    }

    public void displayBookDetails() {
        System.out.println("Book ID: " + bookId);
        System.out.println("Title: " + title);
        System.out.println("Author: " + author);
        System.out.println("Category: " + category);
        System.out.println("Issued: " + (isIssued ? "Yes" : "No"));
    }

    public void markAsIssued() {
        isIssued = true;
    }

    public void markAsReturned() {
        isIssued = false;
    }

    public String toFileString() {
        return bookId + "," + title + "," + author + "," + category + "," + isIssued;
    }

    public static Book fromFileString(String line) {
        String[] p = line.split(",");
        if (p.length < 5) return null;
        Book b = new Book(Integer.parseInt(p[0]), p[1], p[2], p[3]);
        b.isIssued = Boolean.parseBoolean(p[4]);
        return b;
    }

    public int compareTo(Book o) {
        return this.title.compareToIgnoreCase(o.title);
    }
}

class Member {
    int memberId;
    String name;
    String email;
    List<Integer> issuedBooks = new ArrayList<>();

    public Member(int memberId, String name, String email) {
        this.memberId = memberId;
        this.name = name;
        this.email = email;
    }

    public void displayMemberDetails() {
        System.out.println("Member ID: " + memberId);
        System.out.println("Name: " + name);
        System.out.println("Email: " + email);
        System.out.println("Issued Books: " + issuedBooks);
    }

    public void addIssuedBook(int bookId) {
        issuedBooks.add(bookId);
    }

    public void returnIssuedBook(int bookId) {
        issuedBooks.remove(Integer.valueOf(bookId));
    }

    public String toFileString() {
        return memberId + "," + name + "," + email + "," + issuedBooks.toString().replaceAll("[\\[\\] ]", "");
    }

    public static Member fromFileString(String line) {
        String[] p = line.split(",", 4);
        if (p.length < 4) return null;
        Member m = new Member(Integer.parseInt(p[0]), p[1], p[2]);
        if (!p[3].isEmpty()) {
            for (String id : p[3].split(",")) {
                if (!id.isEmpty()) m.issuedBooks.add(Integer.parseInt(id));
            }
        }
        return m;
    }
}

public class LibraryManager {
    Map<Integer, Book> books = new HashMap<>();
    Map<Integer, Member> members = new HashMap<>();
    Scanner sc = new Scanner(System.in);

    public void addBook() {
        System.out.print("Enter Book ID: ");
        int id = sc.nextInt(); sc.nextLine();
        System.out.print("Enter Title: ");
        String title = sc.nextLine();
        System.out.print("Enter Author: ");
        String author = sc.nextLine();
        System.out.print("Enter Category: ");
        String category = sc.nextLine();
        Book b = new Book(id, title, author, category);
        books.put(id, b);
        saveToFile();
        System.out.println("Book added successfully.");
    }

    public void addMember() {
        System.out.print("Enter Member ID: ");
        int id = sc.nextInt(); sc.nextLine();
        System.out.print("Enter Name: ");
        String name = sc.nextLine();
        System.out.print("Enter Email: ");
        String email = sc.nextLine();
        Member m = new Member(id, name, email);
        members.put(id, m);
        saveToFile();
        System.out.println("Member added successfully.");
    }

    public void issueBook() {
        System.out.print("Enter Member ID: ");
        int mid = sc.nextInt();
        System.out.print("Enter Book ID: ");
        int bid = sc.nextInt();
        Book b = books.get(bid);
        Member m = members.get(mid);
        if (b != null && m != null && !b.isIssued) {
            b.markAsIssued();
            m.addIssuedBook(bid);
            saveToFile();
            System.out.println("Book issued successfully.");
        } else System.out.println("Cannot issue book.");
    }

    public void returnBook() {
        System.out.print("Enter Member ID: ");
        int mid = sc.nextInt();
        System.out.print("Enter Book ID: ");
        int bid = sc.nextInt();
        Book b = books.get(bid);
        Member m = members.get(mid);
        if (b != null && m != null && b.isIssued) {
            b.markAsReturned();
            m.returnIssuedBook(bid);
            saveToFile();
            System.out.println("Book returned successfully.");
        } else System.out.println("Cannot return book.");
    }

    public void searchBooks() {
        sc.nextLine();
        System.out.print("Enter keyword to search: ");
        String key = sc.nextLine().toLowerCase();
        for (Book b : books.values()) {
            if (b.title.toLowerCase().contains(key) || b.author.toLowerCase().contains(key) || b.category.toLowerCase().contains(key)) {
                b.displayBookDetails();
                System.out.println();
            }
        }
    }

    public void sortBooks() {
        List<Book> list = new ArrayList<>(books.values());
        Collections.sort(list);
        for (Book b : list) {
            b.displayBookDetails();
            System.out.println();
        }
    }

    public void loadFromFile() {
        try (BufferedReader br = new BufferedReader(new FileReader("books.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                Book b = Book.fromFileString(line);
                if (b != null) books.put(b.bookId, b);
            }
        } catch (Exception e) {}
        try (BufferedReader br = new BufferedReader(new FileReader("members.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                Member m = Member.fromFileString(line);
                if (m != null) members.put(m.memberId, m);
            }
        } catch (Exception e) {}
    }

    public void saveToFile() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("books.txt"))) {
            for (Book b : books.values()) bw.write(b.toFileString() + "\n");
        } catch (Exception e) {}
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("members.txt"))) {
            for (Member m : members.values()) bw.write(m.toFileString() + "\n");
        } catch (Exception e) {}
    }

    public void mainMenu() {
        loadFromFile();
        while (true) {
            System.out.println("===== City Library Digital Management System =====");
            System.out.println("1. Add Book");
            System.out.println("2. Add Member");
            System.out.println("3. Issue Book");
            System.out.println("4. Return Book");
            System.out.println("5. Search Books");
            System.out.println("6. Sort Books by Title");
            System.out.println("7. Exit");
            System.out.print("Enter your choice: ");
            int ch = sc.nextInt();
            switch (ch) {
                case 1: addBook(); break;
                case 2: addMember(); break;
                case 3: issueBook(); break;
                case 4: returnBook(); break;
                case 5: searchBooks(); break;
                case 6: sortBooks(); break;
                case 7: saveToFile(); System.out.println("Exiting..."); return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    public static void main(String[] args) {
        new LibraryManager().mainMenu();
    }
}
 {
    
}
