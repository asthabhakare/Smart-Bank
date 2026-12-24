
package bank_project;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class smart_bank
{
    static String driver = "oracle.jdbc.OracleDriver";
    static String dburl = "jdbc:oracle:thin:@localhost:1521:free";
    static String uname = "YOUR_DB_USERNAME";
    static String pwd = "YOUR_DB_PASSWORD";

    // DATABASE CONNECTION
    public Connection getCon()
    {
        Connection con = null;

        try
        {
            Class.forName(driver);
            con = DriverManager.getConnection(dburl, uname, pwd);
            System.out.println("Connection created!!!");
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }

        return con;
    }

    // GENERATE CUSTOMER ID
    int generate_customer_id()
    {
        int id = 0;

        try
        {
            Connection con = getCon();

            String query = "SELECT NVL(MAX(CUSTOMER_ID),1000)+1 FROM CUSTOMER1";

            PreparedStatement ps = con.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            if(rs.next())
            {
                id = rs.getInt(1);
            }

            rs.close();
            ps.close();
            con.close();
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }

        return id;
    }

    // GENERATE ACCOUNT NUMBER
    int generate_account_number()
    {
        int account_no = 0;

        try
        {
            Connection con = getCon();

            String query = "SELECT NVL(MAX(ACCOUNT_NUMBER),10000)+1 FROM ACCOUNT";

            PreparedStatement ps = con.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            if(rs.next())
            {
                account_no = rs.getInt(1);
            }

            rs.close();
            ps.close();
            con.close();
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }

        return account_no;
    }

    // CUSTOMER REGISTRATION
    void customer_registration()
    {
        System.out.println("--- CUSTOMER REGISTRATION ---");

        try
        {
            Connection con = getCon();

            int customer_id = generate_customer_id();

            System.out.println("Customer ID: " + customer_id);

            System.out.println("Enter customer name:");
            String name = IO.readln();

            System.out.println("Enter date of birth (dd-mm-yyyy):");
            String dob = IO.readln();

            System.out.println("Enter mobile number:");
            String mobile = IO.readln();

            System.out.println("Enter email:");
            String email = IO.readln();

            System.out.println("Enter address:");
            String address = IO.readln();

            System.out.println("Enter Aadhaar number:");
            String aadhaar = IO.readln();

            System.out.println("Enter PAN number:");
            String pan = IO.readln();

            String query = "INSERT INTO CUSTOMER1 VALUES(?,?,TO_DATE(?,'DD-MM-YYYY'),?,?,?,?,?)";

            PreparedStatement ps = con.prepareStatement(query);

            ps.setInt(1, customer_id);
            ps.setString(2, name);
            ps.setString(3, dob);
            ps.setString(4, mobile);
            ps.setString(5, email);
            ps.setString(6, address);
            ps.setString(7, aadhaar);
            ps.setString(8, pan);

            int result = ps.executeUpdate();

            if(result > 0)
            {
                System.out.println("Customer registered successfully!");

                System.out.println("\n----- CUSTOMER DETAILS -----");
                System.out.println("Customer ID: " + customer_id);
                System.out.println("Customer Name: " + name);
                System.out.println("DOB: " + dob);
                System.out.println("Mobile: " + mobile);
                System.out.println("Email: " + email);
                System.out.println("Address: " + address);
                System.out.println("Aadhaar: " + aadhaar);
                System.out.println("PAN: " + pan);
            }
            else
            {
                System.out.println("Customer registration failed!");
            }

            ps.close();
            con.close();
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
    }

    // CUSTOMER LOGIN
    void customer_login()
    {
        System.out.println("------ CUSTOMER LOGIN ------");

        try
        {
            Connection con = getCon();

            System.out.println("Enter customer ID:");
            int customer_id = Integer.parseInt(IO.readln());

            String query = "SELECT * FROM CUSTOMER1 WHERE CUSTOMER_ID=?";

            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, customer_id);

            ResultSet rs = ps.executeQuery();

            if(rs.next())
            {
                System.out.println("Login successful!");
                System.out.println("Welcome " + rs.getString("CUSTOMER_NAME"));
            }
            else
            {
                System.out.println("Invalid customer ID!");
            }

            rs.close();
            ps.close();
            con.close();
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
    }

    // ACCOUNT OPENING
    void account_opeening()
    {
        System.out.println("------- ACCOUNT OPENING -------");

        try
        {
            Connection con = getCon();

            System.out.println("Enter customer ID:");
            int customer_id = Integer.parseInt(IO.readln());

            String query = "SELECT * FROM CUSTOMER1 WHERE CUSTOMER_ID=?";

            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, customer_id);

            ResultSet rs = ps.executeQuery();

            if(rs.next())
            {
                System.out.println("Customer verified successfully!");
                System.out.println("Welcome " + rs.getString("CUSTOMER_NAME"));

                System.out.println("Enter 4 digit account PIN:");
                int pin = Integer.parseInt(IO.readln());

                if(pin < 1000 || pin > 9999)
                {
                    System.out.println("PIN must contain exactly 4 digits!");
                }
                else
                {
                    System.out.println("Enter initial deposit amount:");
                    double amount = Double.parseDouble(IO.readln());

                    if(amount <= 0)
                    {
                        System.out.println("Enter a valid amount!");
                    }
                    else
                    {
                        int account_no = generate_account_number();

                        String query2 = "INSERT INTO ACCOUNT VALUES(?,?,?,?,?)";

                        PreparedStatement ps2 = con.prepareStatement(query2);

                        ps2.setInt(1, account_no);
                        ps2.setString(2, String.valueOf(customer_id));
                        ps2.setInt(3, pin);
                        ps2.setDouble(4, amount);
                        ps2.setString(5, "active");

                        int result = ps2.executeUpdate();

                        if(result > 0)
                        {
                            System.out.println("Account opened successfully!");
                            System.out.println("Account Number: " + account_no);
                            System.out.println("Customer ID: " + customer_id);
                            System.out.println("Balance: " + amount);
                            System.out.println("Account Status: active");
                        }
                        else
                        {
                            System.out.println("Account opening failed!");
                        }

                        ps2.close();
                    }
                }
            }
            else
            {
                System.out.println("Invalid customer ID!");
            }

            rs.close();
            ps.close();
            con.close();
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
    }

    // ACCOUNT LOGIN
    void account_login()
    {
        System.out.println("------- ACCOUNT LOGIN -------");

        try
        {
            Connection con = getCon();

            System.out.println("Enter account number:");
            int account_no = Integer.parseInt(IO.readln());

            System.out.println("Enter 4 digit PIN:");
            int pin = Integer.parseInt(IO.readln());

            String query = "SELECT * FROM ACCOUNT WHERE ACCOUNT_NUMBER=? AND PIN=?";

            PreparedStatement ps = con.prepareStatement(query);

            ps.setInt(1, account_no);
            ps.setInt(2, pin);

            ResultSet rs = ps.executeQuery();

            if(rs.next())
            {
                System.out.println("Account login successful!");
                System.out.println("Account Number: " + rs.getInt("ACCOUNT_NUMBER"));
                System.out.println("Customer ID: " + rs.getString("CUSTOMER_ID"));
                System.out.println("Balance: " + rs.getDouble("BALANCE"));
                System.out.println("Account Status: " + rs.getString("ACCOUNT_STATUS"));
            }
            else
            {
                System.out.println("Invalid account number or PIN!");
            }

            rs.close();
            ps.close();
            con.close();
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
    }

    // CHECK BALANCE
    void check_balance()
    {
        System.out.println("------- CHECK BALANCE -------");

        try
        {
            Connection con = getCon();

            System.out.println("Enter account number:");
            int account_no = Integer.parseInt(IO.readln());

            System.out.println("Enter 4 digit PIN:");
            int pin = Integer.parseInt(IO.readln());

            String query = "SELECT * FROM ACCOUNT WHERE ACCOUNT_NUMBER=? AND PIN=?";

            PreparedStatement ps = con.prepareStatement(query);

            ps.setInt(1, account_no);
            ps.setInt(2, pin);

            ResultSet rs = ps.executeQuery();

            if(rs.next())
            {
                System.out.println("Account verified successfully!");
                System.out.println("Account Number: " + rs.getInt("ACCOUNT_NUMBER"));
                System.out.println("Customer ID: " + rs.getString("CUSTOMER_ID"));
                System.out.println("Available Balance: " + rs.getDouble("BALANCE"));
                System.out.println("Account Status: " + rs.getString("ACCOUNT_STATUS"));
            }
            else
            {
                System.out.println("Invalid account number or PIN!");
            }

            rs.close();
            ps.close();
            con.close();
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
    }

    // DEPOSIT MONEY
    void deposit_money()
    {
        System.out.println("------- DEPOSIT MONEY -------");

        Connection con = null;

        try
        {
            con = getCon();
            con.setAutoCommit(false);

            System.out.println("Enter account number:");
            int account_no = Integer.parseInt(IO.readln());

            System.out.println("Enter 4 digit PIN:");
            int pin = Integer.parseInt(IO.readln());

            String query = "SELECT * FROM ACCOUNT WHERE ACCOUNT_NUMBER=? AND PIN=? FOR UPDATE";

            PreparedStatement ps = con.prepareStatement(query);

            ps.setInt(1, account_no);
            ps.setInt(2, pin);

            ResultSet rs = ps.executeQuery();

            if(rs.next())
            {
                if(!rs.getString("ACCOUNT_STATUS").equalsIgnoreCase("active"))
                {
                    System.out.println("Account is not active!");
                    con.rollback();
                }
                else
                {
                    double old_balance = rs.getDouble("BALANCE");

                    System.out.println("Available Balance: " + old_balance);
                    System.out.println("Enter deposit amount:");

                    double amount = Double.parseDouble(IO.readln());

                    if(amount <= 0)
                    {
                        System.out.println("Enter a valid amount!");
                        con.rollback();
                    }
                    else
                    {
                        double new_balance = old_balance + amount;

                        String update = "UPDATE ACCOUNT SET BALANCE=? WHERE ACCOUNT_NUMBER=?";

                        PreparedStatement ps2 = con.prepareStatement(update);

                        ps2.setDouble(1, new_balance);
                        ps2.setInt(2, account_no);

                        int result = ps2.executeUpdate();

                        if(result > 0)
                        {
                            System.out.println("Enter transaction ID:");
                            int transaction_id = Integer.parseInt(IO.readln());

                            String insert = "INSERT INTO TRANSACTION VALUES(?,?,?, ?,SYSDATE)";

                            PreparedStatement ps3 = con.prepareStatement(insert);

                            ps3.setInt(1, transaction_id);
                            ps3.setInt(2, account_no);
                            ps3.setString(3, "CREDIT");
                            ps3.setDouble(4, amount);

                            ps3.executeUpdate();

                            con.commit();

                            System.out.println("Money deposited successfully!");
                            System.out.println("Transaction ID: " + transaction_id);
                            System.out.println("Deposited Amount: " + amount);
                            System.out.println("Previous Balance: " + old_balance);
                            System.out.println("Updated Balance: " + new_balance);

                            ps3.close();
                        }
                        else
                        {
                            con.rollback();
                            System.out.println("Deposit failed!");
                        }

                        ps2.close();
                    }
                }
            }
            else
            {
                System.out.println("Invalid account number or PIN!");
                con.rollback();
            }

            rs.close();
            ps.close();
        }
        catch(Exception e)
        {
            try
            {
                if(con != null)
                    con.rollback();
            }
            catch(Exception ex)
            {
                ex.printStackTrace();
            }

            e.printStackTrace();
        }
        finally
        {
            try
            {
                if(con != null)
                {
                    con.setAutoCommit(true);
                    con.close();
                }
            }
            catch(Exception e)
            {
                e.printStackTrace();
            }
        }
    }

    // WITHDRAW MONEY WITH DEBIT TRANSACTION
    void withdraw()
    {
        System.out.println("------- WITHDRAW MONEY -------");

        Connection con = null;

        try
        {
            con = getCon();
            con.setAutoCommit(false);

            System.out.println("Enter account number:");
            int account_no = Integer.parseInt(IO.readln());

            System.out.println("Enter 4 digit PIN:");
            int pin = Integer.parseInt(IO.readln());

            String query = "SELECT * FROM ACCOUNT WHERE ACCOUNT_NUMBER=? AND PIN=? FOR UPDATE";

            PreparedStatement ps = con.prepareStatement(query);

            ps.setInt(1, account_no);
            ps.setInt(2, pin);

            ResultSet rs = ps.executeQuery();

            if(rs.next())
            {
                if(!rs.getString("ACCOUNT_STATUS").equalsIgnoreCase("active"))
                {
                    System.out.println("Account is not active!");
                    con.rollback();
                }
                else
                {
                    double old_balance = rs.getDouble("BALANCE");

                    System.out.println("Available Balance: " + old_balance);
                    System.out.println("Enter withdrawal amount:");

                    double amount = Double.parseDouble(IO.readln());

                    if(amount <= 0)
                    {
                        System.out.println("Withdrawal amount must be greater than zero!");
                        con.rollback();
                    }
                    else if(amount > old_balance)
                    {
                        System.out.println("Insufficient balance!");
                        con.rollback();
                    }
                    else
                    {
                        double new_balance = old_balance - amount;

                        String update = "UPDATE ACCOUNT SET BALANCE=? WHERE ACCOUNT_NUMBER=?";

                        PreparedStatement ps2 = con.prepareStatement(update);

                        ps2.setDouble(1, new_balance);
                        ps2.setInt(2, account_no);

                        int result = ps2.executeUpdate();

                        if(result > 0)
                        {
                            System.out.println("Enter transaction ID:");
                            int transaction_id = Integer.parseInt(IO.readln());

                            String insert = "INSERT INTO TRANSACTION VALUES(?,?,?, ?,SYSDATE)";

                            PreparedStatement ps3 = con.prepareStatement(insert);

                            ps3.setInt(1, transaction_id);
                            ps3.setInt(2, account_no);
                            ps3.setString(3, "DEBIT");
                            ps3.setDouble(4, amount);

                            ps3.executeUpdate();

                            con.commit();

                            System.out.println("Money withdrawn successfully!");
                            System.out.println("Transaction ID: " + transaction_id);
                            System.out.println("Account Number: " + account_no);
                            System.out.println("Withdrawn Amount: " + amount);
                            System.out.println("Previous Balance: " + old_balance);
                            System.out.println("Updated Balance: " + new_balance);

                            ps3.close();
                        }
                        else
                        {
                            con.rollback();
                            System.out.println("Withdrawal failed!");
                        }

                        ps2.close();
                    }
                }
            }
            else
            {
                System.out.println("Invalid account number or PIN!");
                con.rollback();
            }

            rs.close();
            ps.close();
        }
        catch(Exception e)
        {
            try
            {
                if(con != null)
                    con.rollback();
            }
            catch(Exception ex)
            {
                ex.printStackTrace();
            }

            e.printStackTrace();
        }
        finally
        {
            try
            {
                if(con != null)
                {
                    con.setAutoCommit(true);
                    con.close();
                }
            }
            catch(Exception e)
            {
                e.printStackTrace();
            }
        }
    }

    // FUND TRANSFER WITH TRANSACTION HANDLING
    void fund_transfer()
    {
        System.out.println("------- FUND TRANSFER -------");

        Connection con = null;

        try
        {
            con = getCon();
            con.setAutoCommit(false);

            System.out.println("Enter sender account number:");
            int sender_account = Integer.parseInt(IO.readln());

            System.out.println("Enter receiver account number:");
            int receiver_account = Integer.parseInt(IO.readln());

            if(sender_account == receiver_account)
            {
                System.out.println("Both account numbers cannot be same!");
                con.rollback();
                return;
            }

            System.out.println("Enter transfer amount:");
            double amount = Double.parseDouble(IO.readln());

            if(amount <= 0)
            {
                System.out.println("Enter a valid amount!");
                con.rollback();
                return;
            }

            // Lock sender account
            String query1 = "SELECT * FROM ACCOUNT WHERE ACCOUNT_NUMBER=? FOR UPDATE";

            PreparedStatement ps1 = con.prepareStatement(query1);
            ps1.setInt(1, sender_account);

            ResultSet rs1 = ps1.executeQuery();

            if(!rs1.next())
            {
                System.out.println("Sender account not found!");
                con.rollback();
                return;
            }

            double sender_balance = rs1.getDouble("BALANCE");
            String sender_status = rs1.getString("ACCOUNT_STATUS");

            if(!sender_status.equalsIgnoreCase("active"))
            {
                System.out.println("Sender account is not active!");
                con.rollback();
                return;
            }

            if(amount > sender_balance)
            {
                System.out.println("Insufficient balance!");
                con.rollback();
                return;
            }

            // Lock receiver account
            String query2 = "SELECT * FROM ACCOUNT WHERE ACCOUNT_NUMBER=? FOR UPDATE";

            PreparedStatement ps2 = con.prepareStatement(query2);
            ps2.setInt(1, receiver_account);

            ResultSet rs2 = ps2.executeQuery();

            if(!rs2.next())
            {
                System.out.println("Receiver account not found!");
                con.rollback();
                return;
            }

            double receiver_balance = rs2.getDouble("BALANCE");
            String receiver_status = rs2.getString("ACCOUNT_STATUS");

            if(!receiver_status.equalsIgnoreCase("active"))
            {
                System.out.println("Receiver account is not active!");
                con.rollback();
                return;
            }

            double new_sender_balance = sender_balance - amount;
            double new_receiver_balance = receiver_balance + amount;

            // Update sender balance
            String update1 = "UPDATE ACCOUNT SET BALANCE=? WHERE ACCOUNT_NUMBER=?";

            PreparedStatement ps3 = con.prepareStatement(update1);

            ps3.setDouble(1, new_sender_balance);
            ps3.setInt(2, sender_account);

            int result1 = ps3.executeUpdate();

            // Update receiver balance
            String update2 = "UPDATE ACCOUNT SET BALANCE=? WHERE ACCOUNT_NUMBER=?";

            PreparedStatement ps4 = con.prepareStatement(update2);

            ps4.setDouble(1, new_receiver_balance);
            ps4.setInt(2, receiver_account);

            int result2 = ps4.executeUpdate();

            if(result1 > 0 && result2 > 0)
            {
                System.out.println("Enter sender DEBIT transaction ID:");
                int debit_id = Integer.parseInt(IO.readln());

                System.out.println("Enter receiver CREDIT transaction ID:");
                int credit_id = Integer.parseInt(IO.readln());

                if(debit_id == credit_id)
                {
                    System.out.println("Transaction IDs must be different!");
                    con.rollback();
                    return;
                }

                // Insert sender DEBIT transaction
                String insert1 = "INSERT INTO TRANSACTION VALUES(?,?,?,?,SYSDATE)";

                PreparedStatement ps5 = con.prepareStatement(insert1);

                ps5.setInt(1, debit_id);
                ps5.setInt(2, sender_account);
                ps5.setString(3, "DEBIT");
                ps5.setDouble(4, amount);

                ps5.executeUpdate();

                // Insert receiver CREDIT transaction
                String insert2 = "INSERT INTO TRANSACTION VALUES(?,?,?,?,SYSDATE)";

                PreparedStatement ps6 = con.prepareStatement(insert2);

                ps6.setInt(1, credit_id);
                ps6.setInt(2, receiver_account);
                ps6.setString(3, "CREDIT");
                ps6.setDouble(4, amount);

                ps6.executeUpdate();

                // Both account updates and both transaction records saved together
                con.commit();

                System.out.println("\nFund transfer successful!");
                System.out.println("Sender Account: " + sender_account);
                System.out.println("Receiver Account: " + receiver_account);
                System.out.println("Transferred Amount: " + amount);
                System.out.println("Sender Balance: " + new_sender_balance);
                System.out.println("Receiver Balance: " + new_receiver_balance);

                ps3.close();
                ps4.close();
                ps5.close();
                ps6.close();
            }
            else
            {
                con.rollback();
                System.out.println("Transfer failed!");
            }

            rs1.close();
            rs2.close();
            ps1.close();
            ps2.close();
        }
        catch(Exception e)
        {
            try
            {
                if(con != null)
                    con.rollback();
            }
            catch(Exception ex)
            {
                ex.printStackTrace();
            }

            System.out.println("Fund transfer failed. Transaction rolled back.");
            e.printStackTrace();
        }
        finally
        {
            try
            {
                if(con != null)
                {
                    con.setAutoCommit(true);
                    con.close();
                }
            }
            catch(Exception e)
            {
                e.printStackTrace();
            }
        }
    }

    // MINI STATEMENT
    void mini_statement()
    {
        System.out.println("------- MINI STATEMENT -------");

        try
        {
            Connection con = getCon();

            System.out.println("Enter account number:");
            int account_no = Integer.parseInt(IO.readln());

            System.out.println("Enter 4 digit PIN:");
            int pin = Integer.parseInt(IO.readln());

            String query = "SELECT * FROM ACCOUNT WHERE ACCOUNT_NUMBER=? AND PIN=?";

            PreparedStatement ps = con.prepareStatement(query);

            ps.setInt(1, account_no);
            ps.setInt(2, pin);

            ResultSet rs = ps.executeQuery();

            if(rs.next())
            {
                System.out.println("Account verified!");

                String query2 = "SELECT * FROM TRANSACTION WHERE ACCOUNT_NUMBER=? ORDER BY TRANSACTION_ID DESC FETCH FIRST 10 ROWS ONLY";

                PreparedStatement ps2 = con.prepareStatement(query2);

                ps2.setInt(1, account_no);

                ResultSet rs2 = ps2.executeQuery();

                System.out.println("\nTRANSACTION ID\tACCOUNT NO\tTYPE\tAMOUNT\tDATE");

                while(rs2.next())
                {
                    System.out.println(
                        rs2.getInt("TRANSACTION_ID") + "\t" +
                        rs2.getInt("ACCOUNT_NUMBER") + "\t" +
                        rs2.getString("TRANSACTION_TYPE") + "\t" +
                        rs2.getDouble("AMOUNT") + "\t" +
                        rs2.getDate("TRANSACTION_DATE")
                    );
                }

                rs2.close();
                ps2.close();
            }
            else
            {
                System.out.println("Invalid account number or PIN!");
            }

            rs.close();
            ps.close();
            con.close();
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
    }

    // CHANGE PIN
    public void change_pin()
    {
        try
        {
            Connection con = getCon();

            System.out.println("------- CHANGE PIN -------");

            System.out.println("Enter account number:");
            int account_no = Integer.parseInt(IO.readln());

            System.out.println("Enter current 4 digit PIN:");
            int old_pin = Integer.parseInt(IO.readln());

            String query = "SELECT * FROM ACCOUNT WHERE ACCOUNT_NUMBER=? AND PIN=?";

            PreparedStatement ps = con.prepareStatement(query);

            ps.setInt(1, account_no);
            ps.setInt(2, old_pin);

            ResultSet rs = ps.executeQuery();

            if(rs.next())
            {
                System.out.println("Account verified successfully!");

                System.out.println("Enter new 4 digit PIN:");
                int new_pin = Integer.parseInt(IO.readln());

                System.out.println("Confirm new 4 digit PIN:");
                int confirm_pin = Integer.parseInt(IO.readln());

                if(new_pin < 1000 || new_pin > 9999)
                {
                    System.out.println("PIN must contain exactly 4 digits!");
                }
                else if(new_pin == old_pin)
                {
                    System.out.println("New PIN must be different from old PIN!");
                }
                else if(new_pin != confirm_pin)
                {
                    System.out.println("Confirmation PIN not matched!");
                }
                else
                {
                    String update = "UPDATE ACCOUNT SET PIN=? WHERE ACCOUNT_NUMBER=?";

                    PreparedStatement ps2 = con.prepareStatement(update);

                    ps2.setInt(1, new_pin);
                    ps2.setInt(2, account_no);

                    int result = ps2.executeUpdate();

                    if(result > 0)
                        System.out.println("PIN changed successfully!");
                    else
                        System.out.println("PIN change failed!");

                    ps2.close();
                }
            }
            else
            {
                System.out.println("Invalid account number or PIN!");
            }

            rs.close();
            ps.close();
            con.close();
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
    }

    // ADMIN LOGIN
    public void admin_login()
    {
        try
        {
            Connection con = getCon();

            System.out.println("------- ADMIN LOGIN -------");

            System.out.println("Enter username:");
            String username = IO.readln();

            System.out.println("Enter password:");
            String password = IO.readln();

            String query = "SELECT * FROM ADMIN WHERE ADMIN_USERNAME=? AND ADMIN_PASSWORD=?";

            PreparedStatement ps = con.prepareStatement(query);

            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if(rs.next())
            {
                System.out.println("Admin login successful!");
                System.out.println("Welcome Admin!");

                rs.close();
                ps.close();
                con.close();

                admin_dashboard();
                return;
            }
            else
            {
                System.out.println("Invalid username or password!");
            }

            rs.close();
            ps.close();
            con.close();
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
    }

    // ADMIN DASHBOARD
    void admin_dashboard()
    {
        while(true)
        {
            System.out.println("\n========== ADMIN DASHBOARD ==========");
            System.out.println("1. View All Customers");
            System.out.println("2. Search Customer");
            System.out.println("3. View All Accounts");
            System.out.println("4. View All Transactions");
            System.out.println("5. Search Transaction");
            System.out.println("6. Freeze Account");
            System.out.println("7. Unfreeze Account");
            System.out.println("8. Daily Transaction Summary");
            System.out.println("9. Admin Logout");

            System.out.println("Enter your choice:");
            int choice = Integer.parseInt(IO.readln());

            switch(choice)
            {
                case 1:
                    view_all_customer();
                    break;

                case 2:
                    search_customer();
                    break;

                case 3:
                    view_all_account();
                    break;

                case 4:
                    view_all_trasaction();
                    break;

                case 5:
                    search_trasanction();
                    break;

                case 6:
                    freeze_account();
                    break;

                case 7:
                    unfreeze_account();
                    break;

                case 8:
                    daily_transaction_summary();
                    break;

                case 9:
                    logout();
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    // VIEW ALL CUSTOMERS
    void view_all_customer()
    {
        System.out.println("------- VIEW ALL CUSTOMERS -------");

        try
        {
            Connection con = getCon();

            String query = "SELECT * FROM CUSTOMER1";

            PreparedStatement ps = con.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            while(rs.next())
            {
                System.out.println("----------------------------");
                System.out.println("Customer ID: " + rs.getString(1));
                System.out.println("Customer Name: " + rs.getString(2));
                System.out.println("DOB: " + rs.getDate(3));
                System.out.println("Mobile: " + rs.getString(4));
                System.out.println("Email: " + rs.getString(5));
                System.out.println("Address: " + rs.getString(6));
                System.out.println("Aadhaar: " + rs.getString(7));
                System.out.println("PAN: " + rs.getString(8));
            }

            rs.close();
            ps.close();
            con.close();
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
    }

    // SEARCH CUSTOMER
    void search_customer()
    {
        System.out.println("------- SEARCH CUSTOMER -------");

        try
        {
            Connection con = getCon();

            System.out.println("Enter customer ID:");
            String id = IO.readln();

            String query = "SELECT * FROM CUSTOMER1 WHERE CUSTOMER_ID=?";

            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, id);

            ResultSet rs = ps.executeQuery();

            if(rs.next())
            {
                System.out.println("Customer available!");
                System.out.println("Customer ID: " + rs.getString(1));
                System.out.println("Customer Name: " + rs.getString(2));
                System.out.println("DOB: " + rs.getDate(3));
                System.out.println("Mobile: " + rs.getString(4));
                System.out.println("Email: " + rs.getString(5));
                System.out.println("Address: " + rs.getString(6));
                System.out.println("Aadhaar: " + rs.getString(7));
                System.out.println("PAN: " + rs.getString(8));
            }
            else
            {
                System.out.println("Customer not found!");
            }

            rs.close();
            ps.close();
            con.close();
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
    }

    // VIEW ALL ACCOUNTS
    void view_all_account()
    {
        System.out.println("------- VIEW ALL ACCOUNTS -------");

        try
        {
            Connection con = getCon();

            String query = "SELECT * FROM ACCOUNT";

            PreparedStatement ps = con.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            while(rs.next())
            {
                System.out.println("----------------------------");
                System.out.println("Account Number: " + rs.getInt(1));
                System.out.println("Customer ID: " + rs.getString(2));
                System.out.println("PIN: " + rs.getInt(3));
                System.out.println("Balance: " + rs.getDouble(4));
                System.out.println("Account Status: " + rs.getString(5));
            }

            rs.close();
            ps.close();
            con.close();
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
    }

    // VIEW ALL TRANSACTIONS
    void view_all_trasaction()
    {
        System.out.println("------- VIEW ALL TRANSACTIONS -------");

        try
        {
            Connection con = getCon();

            String query = "SELECT * FROM TRANSACTION";

            PreparedStatement ps = con.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            while(rs.next())
            {
                System.out.println("----------------------------");
                System.out.println("Transaction ID: " + rs.getInt(1));
                System.out.println("Account Number: " + rs.getInt(2));
                System.out.println("Transaction Type: " + rs.getString(3));
                System.out.println("Amount: " + rs.getDouble(4));
                System.out.println("Transaction Date: " + rs.getDate(5));
            }

            rs.close();
            ps.close();
            con.close();
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
    }

    // SEARCH TRANSACTION
    void search_trasanction()
    {
        System.out.println("------- SEARCH TRANSACTION -------");

        try
        {
            Connection con = getCon();

            System.out.println("Enter transaction ID:");
            int id = Integer.parseInt(IO.readln());

            String query = "SELECT * FROM TRANSACTION WHERE TRANSACTION_ID=?";

            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, id);

            ResultSet rs = ps.executeQuery();

            if(rs.next())
            {
                System.out.println("Transaction ID: " + rs.getInt(1));
                System.out.println("Account Number: " + rs.getInt(2));
                System.out.println("Transaction Type: " + rs.getString(3));
                System.out.println("Amount: " + rs.getDouble(4));
                System.out.println("Transaction Date: " + rs.getDate(5));
            }
            else
            {
                System.out.println("Transaction not found!");
            }

            rs.close();
            ps.close();
            con.close();
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
    }

    // FREEZE ACCOUNT
    public void freeze_account()
    {
        try
        {
            Connection con = getCon();

            System.out.println("Enter account number:");
            int account_no = Integer.parseInt(IO.readln());

            String query = "SELECT ACCOUNT_STATUS FROM ACCOUNT WHERE ACCOUNT_NUMBER=?";

            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, account_no);

            ResultSet rs = ps.executeQuery();

            if(rs.next())
            {
                String status = rs.getString("ACCOUNT_STATUS");

                if(status.equalsIgnoreCase("froze"))
                {
                    System.out.println("Account is already frozen!");
                }
                else
                {
                    String update = "UPDATE ACCOUNT SET ACCOUNT_STATUS=? WHERE ACCOUNT_NUMBER=?";

                    PreparedStatement ps2 = con.prepareStatement(update);

                    ps2.setString(1, "froze");
                    ps2.setInt(2, account_no);

                    int result = ps2.executeUpdate();

                    if(result > 0)
                        System.out.println("Account frozen successfully!");
                    else
                        System.out.println("Account freeze failed!");

                    ps2.close();
                }
            }
            else
            {
                System.out.println("Account not found!");
            }

            rs.close();
            ps.close();
            con.close();
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
    }

    // UNFREEZE ACCOUNT
    public void unfreeze_account()
    {
        try
        {
            Connection con = getCon();

            System.out.println("Enter account number:");
            int account_no = Integer.parseInt(IO.readln());

            String query = "SELECT ACCOUNT_STATUS FROM ACCOUNT WHERE ACCOUNT_NUMBER=?";

            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, account_no);

            ResultSet rs = ps.executeQuery();

            if(rs.next())
            {
                String status = rs.getString("ACCOUNT_STATUS");

                if(status.equalsIgnoreCase("active"))
                {
                    System.out.println("Account is already active!");
                }
                else
                {
                    String update = "UPDATE ACCOUNT SET ACCOUNT_STATUS=? WHERE ACCOUNT_NUMBER=?";

                    PreparedStatement ps2 = con.prepareStatement(update);

                    ps2.setString(1, "active");
                    ps2.setInt(2, account_no);

                    int result = ps2.executeUpdate();

                    if(result > 0)
                        System.out.println("Account activated successfully!");
                    else
                        System.out.println("Account activation failed!");

                    ps2.close();
                }
            }
            else
            {
                System.out.println("Account not found!");
            }

            rs.close();
            ps.close();
            con.close();
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
    }

    // DAILY TRANSACTION SUMMARY
    public void daily_transaction_summary()
    {
        try
        {
            Connection con = getCon();

            String query =
                "SELECT TRANSACTION_TYPE, COUNT(*) AS TOTAL_TRANSACTIONS, " +
                "SUM(AMOUNT) AS TOTAL_AMOUNT " +
                "FROM TRANSACTION " +
                "WHERE TRUNC(TRANSACTION_DATE)=TRUNC(SYSDATE) " +
                "GROUP BY TRANSACTION_TYPE";

            PreparedStatement ps = con.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            int total_transactions = 0;
            double grand_total = 0;

            System.out.println("\n------ DAILY TRANSACTION SUMMARY ------");

            boolean found = false;

            while(rs.next())
            {
                found = true;

                String type = rs.getString("TRANSACTION_TYPE");
                int count = rs.getInt("TOTAL_TRANSACTIONS");
                double amount = rs.getDouble("TOTAL_AMOUNT");

                System.out.println("\nTransaction Type: " + type);
                System.out.println("Total Count: " + count);
                System.out.println("Total Amount: " + amount);

                total_transactions += count;
                grand_total += amount;
            }

            if(found)
            {
                System.out.println("----------------------------");
                System.out.println("Total Transactions: " + total_transactions);
                System.out.println("Grand Total Amount: " + grand_total);
            }
            else
            {
                System.out.println("No transactions today!");
            }

            rs.close();
            ps.close();
            con.close();
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
    }

    // ADMIN LOGOUT
    public void logout()
    {
        System.out.println("\n--------------------------------");
        System.out.println("Admin logged out successfully!");
        System.out.println("Thank you for using SmartBank");
        System.out.println("--------------------------------");
    }

    // MAIN METHOD
    public static void main(String[] args)
    {
        smart_bank o1 = new smart_bank();

        while(true)
        {
            System.out.println("\n========== SMART BANK ==========");
            System.out.println("1. Customer Registration");
            System.out.println("2. Customer Login");
            System.out.println("3. Account Opening");
            System.out.println("4. Account Login");
            System.out.println("5. Check Balance");
            System.out.println("6. Deposit Money");
            System.out.println("7. Withdraw Money");
            System.out.println("8. Fund Transfer");
            System.out.println("9. Mini Statement");
            System.out.println("10. Change PIN");
            System.out.println("11. Admin Login");
            System.out.println("12. Exit");

            System.out.println("Enter your choice:");

            int choice = Integer.parseInt(IO.readln());

            switch(choice)
            {
                case 1:
                    o1.customer_registration();
                    break;

                case 2:
                    o1.customer_login();
                    break;

                case 3:
                    o1.account_opeening();
                    break;

                case 4:
                    o1.account_login();
                    break;

                case 5:
                    o1.check_balance();
                    break;

                case 6:
                    o1.deposit_money();
                    break;

                case 7:
                    o1.withdraw();
                    break;

                case 8:
                    o1.fund_transfer();
                    break;

                case 9:
                    o1.mini_statement();
                    break;

                case 10:
                    o1.change_pin();
                    break;

                case 11:
                    o1.admin_login();
                    break;

                case 12:
                    System.out.println("Thank you for using Smart Bank!");
                    System.exit(0);
                    break;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
}
