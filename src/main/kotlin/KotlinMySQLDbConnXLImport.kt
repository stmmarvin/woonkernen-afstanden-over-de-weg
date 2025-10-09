import org.apache.poi.ss.usermodel.CellType
import org.apache.poi.ss.usermodel.DataFormatter
import org.apache.poi.util.IOUtils
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.FileInputStream
import java.sql.Connection
import java.sql.DriverManager
import java.sql.PreparedStatement
import java.util.Locale

fun main() {
    Class.forName("com.mysql.cj.jdbc.Driver")

    // --- CONFIGURATION ---
    // Load the MySQL JDBC driver.
    val dbUrl = "jdbc:mysql://localhost:3306/your_schema?useSSL=false&rewriteBatchedStatements=true&cachePrepStmts=true&useServerPrepStmts=false&allowLoadLocalInfile=true"
    val dbUser = "root"
    val dbPass = ""

    val excelFilePath = "C:\\Users\\marvi\\OneDrive\\Documenten\\woonkernen-2017-afstanden-over-de-weg 1.xlsx"
    val sql = "INSERT INTO Afstanden_Woonkernen (Van_Postcode, Naar_Postcode, Afstand_Km) VALUES (?, ?, ?)"

    var connection: Connection? = null
    var pstmt: PreparedStatement? = null

    try {
        // connect
        connection = DriverManager.getConnection(dbUrl, dbUser, dbPass)
        println("Step 1: Database connection successful.")
        connection.autoCommit = false
        pstmt = connection.prepareStatement(sql)

        // voorkom POI size-limiet errors (optioneel, had je eerder)
        IOUtils.setByteArrayMaxOverride(600_000_000)

        val dataFormatter = DataFormatter()
        val batchSize = 5000
        var rowsInBatch = 0
        var totalInserted = 0L

        FileInputStream(excelFilePath).use { fis ->
            println("Step 2: Excel file opened from path: $excelFilePath")
            val workbook = XSSFWorkbook(fis)
            val sheet = workbook.getSheetAt(0)
            println("   -> Number of rows in sheet: ${sheet.lastRowNum}")
            val headerRow = sheet.getRow(0)

            val destinations = mutableListOf<String>()
            for (cell in headerRow) {
                if (cell.columnIndex == 0) continue
                destinations.add(dataFormatter.formatCellValue(cell).trim())
            }
            println("   -> Number of destinations found in header: ${destinations.size}")

            val totalExpected = sheet.lastRowNum.toLong() * destinations.size.toLong()

            for (rowIndex in 1..sheet.lastRowNum) {
                val currentRow = sheet.getRow(rowIndex) ?: continue
                val fromPostcode = dataFormatter.formatCellValue(currentRow.getCell(0)).trim()

                for (cellIndex in 1 until currentRow.lastCellNum) {
                    val distanceCell = currentRow.getCell(cellIndex)
                    if (distanceCell != null && distanceCell.cellType != CellType.BLANK) {
                        val distance = distanceCell.numericCellValue
                        val toPostcode = destinations[cellIndex - 1]

                        pstmt.setString(1, fromPostcode)
                        pstmt.setString(2, toPostcode)
                        pstmt.setDouble(3, distance)
                        pstmt.addBatch()
                        rowsInBatch++

                        // Execute batch if the batch size is reached
                        if (rowsInBatch >= batchSize) {
                            pstmt.executeBatch()
                            pstmt.clearBatch()
                            connection.commit()
                            totalInserted += rowsInBatch
                            val pct = totalInserted * 100.0 / totalExpected
                            println("   -> $totalInserted records inserted so far... (${String.format(Locale.US, "%.2f", pct)}%)")
                                rowsInBatch = 0
                            }
                        }
                    }
                }

                if (rowsInBatch > 0) {
                    pstmt.executeBatch()
                    pstmt.clearBatch()
                    connection.commit()
                    totalInserted += rowsInBatch
                    val pct = totalInserted * 100.0 / totalExpected
                    println("   -> Final flush. Total inserted: $totalInserted (${String.format(Locale.US, "%.2f", pct)}%)")
                    }
                            println("Step 4: Import finished. Total inserted: $totalInserted")
                }

            } catch (e: Exception) {
            println("❌ ERROR: ${e.message}")
            e.printStackTrace()
            connection?.rollback()
        } finally {
            pstmt?.close()
            connection?.close()
            println("Step 5: Script finished. Connections closed.")
        }
  }
