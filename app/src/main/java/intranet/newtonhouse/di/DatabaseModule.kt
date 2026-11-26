package intranet.newtonhouse.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import intranet.newtonhouse.data.UserPreferences
import intranet.newtonhouse.data.local.EduBridgeDatabase
import intranet.newtonhouse.data.local.dao.AttendanceDao
import intranet.newtonhouse.data.local.dao.MarkDao
import intranet.newtonhouse.data.local.dao.NoticeDao
import intranet.newtonhouse.data.local.dao.StudentDao
import intranet.newtonhouse.data.local.dao.UserDao
import intranet.newtonhouse.data.remote.EduBridgeApi
import intranet.newtonhouse.data.repository.StudentRepo
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): EduBridgeDatabase =
        Room.databaseBuilder(
            context,
            EduBridgeDatabase::class.java,
            EduBridgeDatabase.DATABASE_NAME
        ).build()

    @Provides
    fun provideUserDao(database: EduBridgeDatabase): UserDao = database.userDao()

    @Provides
    fun provideStudentDao(database: EduBridgeDatabase): StudentDao = database.studentDao()

    @Provides
    fun provideMarkDao(database: EduBridgeDatabase): MarkDao = database.markDao()

    @Provides
    fun provideAttendanceDao(database: EduBridgeDatabase): AttendanceDao = database.attendanceDao()

    @Provides
    fun provideNoticeDao(database: EduBridgeDatabase): NoticeDao = database.noticeDao()

    // StudentRepo takes a function for the token, so Hilt cannot build it by itself.
    @Provides
    @Singleton
    fun provideStudentRepo(
        api: EduBridgeApi,
        studentDao: StudentDao,
        prefs: UserPreferences
    ): StudentRepo = StudentRepo(api, studentDao) { prefs.getAccessToken() }
}
