import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.FileInputStream
import java.sql.Connection
import java.sql.DriverManager
import java.sql.PreparedStatement

fun main() {
    // --- ⚙️ INSTELLINGEN ---
    Class.forName("com.mysql.cj.jdbc.Driver") // Laad de MySQL JDBC
    val dbUrl = "jdbc:mysql://localhost:3306/your_schema?useSSL=false"
    val dbUser = "root"
    val dbPass = ""
    val excelFilePath = "C:\\Users\\marvi\\OneDrive\\Documenten\\woonkernen-2017-afstanden-over-de-weg 1.xlsx"

    val sql = "INSERT INTO Afstanden_Woonkernen (Van_Postcode, Naar_Postcode, Afstand_Km) VALUES (?, ?, ?)"

    // --- VERBINDING EN IMPORT ---
    var connection: Connection? = null
    var pstmt: PreparedStatement? = null

    try {
        // Stap 1: Maak verbinding met de database
        connection = DriverManager.getConnection(dbUrl, dbUser, dbPass)
        println("✅ Stap 1: Databaseverbinding succesvol.")

        connection.autoCommit = false // Zet auto-commit uit voor batch-verwerking
        pstmt = connection.prepareStatement(sql)

        var rijenInBatch = 0
        FileInputStream(excelFilePath).use { fis ->
            // Stap 2: Open en lees het Excel-bestand
            println("✅ Stap 2: Excel-bestand geopend vanaf pad: $excelFilePath")
            val workbook = XSSFWorkbook(fis)
            val sheet = workbook.getSheetAt(0)
            println("   -> Aantal rijen in sheet: ${sheet.lastRowNum}")

            // Lees de bestemmingen uit de header-rij
            val headerRow = sheet.getRow(0)
            val bestemmingen = mutableListOf<String>()
            for (cellIndex in 1 until headerRow.lastCellNum) {
                bestemmingen.add(headerRow.getCell(cellIndex).toString())
            }
            println("   -> Aantal bestemmingen in header gevonden: ${bestemmingen.size}")

            // Stap 3: Verwerk de data-rijen
            for (rowIndex in 1..sheet.lastRowNum) {
                val currentRow = sheet.getRow(rowIndex) ?: continue
                val vanWoonkern = currentRow.getCell(0).toString()

                for (cellIndex in 1 until currentRow.lastCellNum) {
                    val afstandCell = currentRow.getCell(cellIndex)
                    if (afstandCell != null) {
                        val afstand = afstandCell.numericCellValue
                        val naarWoonkern = bestemmingen[cellIndex - 1] // Correcte bestemming koppelen

                        // Voeg data toe aan de batch voor later invoegen
                        pstmt.setString(1, vanWoonkern)
                        pstmt.setString(2, naarWoonkern)
                        pstmt.setDouble(3, afstand)
                        pstmt.addBatch()
                        rijenInBatch++
                    }
                }
            }
            println("✅ Stap 3: Alle rijen verwerkt. Totaal records voorbereid: $rijenInBatch")
        }

        // Stap 4: Voer de batch-import uit
        if (rijenInBatch > 0) {
            println("⏳ Bezig met importeren naar de database...")
            pstmt.executeBatch()
            connection.commit() // Sla de wijzigingen definitief op
            println("✅ Stap 4: Import succesvol voltooid!")
        } else {
            println("⚠️ Waarschuwing: Geen rijen gevonden om te importeren.")
        }

    } catch (e: Exception) {
        // Bij een fout, print de details en draai alles terug
        println("❌ FOUT: Er is een fout opgetreden tijdens het importeren.")
        e.printStackTrace()
        connection?.rollback()
    } finally {
        // Stap 5: Sluit alles netjes af
        pstmt?.close()
        connection?.close()
        println("✅ Stap 5: Script is klaar. Verbindingen gesloten.")
    }
}