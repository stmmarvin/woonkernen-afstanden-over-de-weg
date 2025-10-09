import java.io.BufferedReader
import java.io.FileReader
import java.sql.Connection
import java.sql.DriverManager
import java.sql.PreparedStatement
import org.apache.poi.util.IOUtils

fun main() {
    // --- CONFIGURATION ---
    // Load the MySQL JDBC driver.
    Class.forName("com.mysql.cj.jdbc.Driver")

    // The connection string for the database.
    val dbUrl = "jdbc:mysql://localhost:3306/your_schema?useSSL=false"
    val dbUser = "root"
    val dbPass = ""

    // The absolute path to the Excel file you want to import.
    val csvFilePath = "C:\\Users\\marvi\\OneDrive\\Documenten\\woonkernen-2017-afstanden-over-de-weg 1.csv"

    // The SQL query for inserting data. The question marks (?) are placeholders
    // that will be filled in later with actual data. This is a PreparedStatement.
    val sql = "INSERT INTO Afstanden_Woonkernen (Van_Postcode, Naar_Postcode, Afstand_Km) VALUES (?, ?, ?)"

    // --- CONNECTION AND IMPORT ---
    // Declare connection variables outside the try-catch block so they can be accessed in the finally block.
    var connection: Connection? = null
    var pstmt: PreparedStatement? = null

    try {
        // Step 1: Establish the database connection.
        // DriverManager attempts to connect to the database using the provided credentials.
        connection = DriverManager.getConnection(dbUrl, dbUser, dbPass)
        println("✅ Step 1: Database connection successful.")

        // Disable auto-commit to handle the transaction manually.
        // This is crucial for batch processing, as it groups all inserts into a single transaction.
        connection.autoCommit = false
        
        // Prepare the SQL statement for execution.
        pstmt = connection.prepareStatement(sql)
        var rowsInBatch = 0

        // Open the Excel file using a BufferedReader.
        // .use { ... } ensures the file stream is automatically closed afterward.
        BufferedReader(FileReader(csvFilePath)).use { reader ->
            println("Step 2: CSV file opened from path: $csvFilePath")

            val lines = reader.readLines()
            if (lines.isEmpty()) {
                println("Error: The CSV file is empty.")
                return
            }

            // Determine the delimiter by checking the first line
            val delimiter = if (lines[0].contains(",")) ";" else ";"

            val headerParts = lines[0].split(delimiter).map { it.trim() }
            val destinations = headerParts.drop(1)
            println("   -> Number of destinations found: ${destinations.size}")

            for(i in 1 until lines.size) {
                val parts = lines[i].split(delimiter).map { it.trim() }
                if (parts.isEmpty() || parts[0].isEmpty()) continue

                val fromPostcode = parts[0]

                // Loop through all rows in the sheet, starting from the second row (index 1).
                for (j in 1 until parts.size) {
                    if (j - 1 >= destinations.size) {

                       continue
                    }
                        val toPostcode = destinations[j - 1]
                        val cellValue = parts[j]

                        val distance = cellValue.replace(",", ".").toDoubleOrNull()
                        if (distance != null) {
                            pstmt.setString(1, fromPostcode)
                            pstmt.setString(2, toPostcode)
                            pstmt.setDouble(3, distance)
                            pstmt.addBatch() // Add the prepared statement to the current batch.
                            rowsInBatch++
                        }
                    }
                }

            println("Step 3: All rows processed. Total records prepared: $rowsInBatch")
        }

        // Step 4: Execute the batch import.
        if (rowsInBatch > 0) {
            println(" Importing data into the database...")
            // This sends all the staged (batched) queries to the database at once.
            pstmt.executeBatch()
            // This permanently saves all the changes from the transaction to the database.
            connection.commit()
            println("Step 4: Import completed successfully!")
        } else {
            println("Warning!: No rows found to import.")
        }

    } catch (e: Exception) {
        // If any error occurs during the try block, this code will execute.
        println("ERROR: An error occurred during the import process.")
        e.printStackTrace() // Prints the detailed error message and stack trace.
        // This reverts all changes made during the transaction, ensuring data integrity.
        connection?.rollback()
    } finally {
        // Step 5: Clean up resources.
        // This block always executes, regardless of success or failure in the try block.
        // Close the PreparedStatement and Connection to free up database resources.
        pstmt?.close()
        connection?.close()
        println("Step 5: Script finished. Connections closed.")
    }
}