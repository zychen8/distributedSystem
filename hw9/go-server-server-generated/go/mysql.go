package swagger

import (
	"database/sql"
	"fmt"
	"log"

	_ "github.com/go-sql-driver/mysql"
)

var DB *sql.DB

func InitMySQL() {
	dsn := fmt.Sprintf("%s:%s@tcp(%s:%d)/%s",
		"mydbuser", "mydbpass123", "albumstore.cz1ph37a8ldv.us-west-2.rds.amazonaws.com", 3306, "albumstore") 

	var err error
	DB, err = sql.Open("mysql", dsn)
	if err != nil {
		log.Fatal("Failed to connect to MySQL:", err)
	}

	err = DB.Ping()
	if err != nil {
		log.Fatal("MySQL ping failed:", err)
	}

	log.Println("Connected to MySQL")
}
