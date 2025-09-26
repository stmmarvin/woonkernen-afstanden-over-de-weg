import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.FileOutputStream
import java.sql.DriverManager



fun main() {
    Class.forName("com.mysql.cj.jdbc.Driver")

    val url = "jdbc:mysql://localhost:3306/your_schema?useSSL=false"
    val user = "root"
    val password = ""
    val connection = DriverManager.getConnection(url, user, password)
    println("✅ Database connection established.")

    val statement = connection.createStatement()
    val resultSet = statement.executeQuery("SELECT * FROM afstanden_woonkernen")
    println(" ✅ Query executed, fetching data...")
    val workbook = XSSFWorkbook()
    val worksheet = workbook.createSheet("woonkernen-2017-afstanden-over-de-weg")
    val metaData = resultSet.metaData
    val columnCount = metaData.columnCount

    var r = 0
    var row = worksheet.createRow(r)
    for (i in 1..columnCount) {
        val cell = row.createCell(i - 1)
        cell.setCellValue(metaData.getColumnName(i).uppercase())
    }

    r += 1
    while (resultSet.next()) {
        row = worksheet.createRow(r)
        for (i in 1..columnCount) {
            val cell = row.createCell(i - 1)
            cell.setCellValue(resultSet.getString(i))
        }
        r += 1
    }

    FileOutputStream("C:/Users/marvi/OneDrive/Documenten/geëxporteerde_data_vanuit_database1.xlsx").use { fileout ->
        workbook.write(fileout)
    }
    println( "✅ Data exported to Excel file successfully.")
    workbook.close()
    statement.close()
    connection.close()
}


