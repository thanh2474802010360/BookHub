package vn.edu.vlu.bookhub
import android.app.Application
import vn.edu.vlu.bookhub.data.BookRepository
import vn.edu.vlu.bookhub.data.local.BookDatabase
import vn.edu.vlu.bookhub.data.AuthRepository
class BookHubApp : Application() {
 val database by lazy { BookDatabase.get(this) }
 val auth by lazy { AuthRepository(this) }
 val books by lazy { BookRepository(this, database) }
}
