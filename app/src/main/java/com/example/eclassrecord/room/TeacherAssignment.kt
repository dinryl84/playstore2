import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.eclassrecord.room.Section
import com.example.eclassrecord.room.Subject
import com.example.eclassrecord.room.Teacher

@Entity(
    tableName = "teacher_assignments",
    foreignKeys = [
        ForeignKey(
            entity = Teacher::class,
            parentColumns = ["id"],
            childColumns = ["teacherId"],
            onDelete = ForeignKey.CASCADE),
        ForeignKey(
            entity = Subject::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Section::class,
            parentColumns = ["id"],
            childColumns = ["sectionId"],
            onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("teacherId"), Index("subjectId"), Index("sectionId")]
)
data class TeacherAssignment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val teacherId: Int,
    val subjectId: Int,
    val sectionId: Int
)
