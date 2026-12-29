package de.eknoes.inofficialgolem

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.preference.EditTextPreference
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.PreferenceManager
import de.eknoes.inofficialgolem.ArticleFragment.FORCE_WEBVIEW
import de.eknoes.inofficialgolem.ArticleFragment.NO_ARTICLE


class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.settings_activity)
        supportFragmentManager
            .beginTransaction()
            .replace(R.id.settings, SettingsFragment())
            .commit()
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    class SettingsFragment : PreferenceFragmentCompat() {
        override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
            setPreferencesFromResource(R.xml.preferences, rootKey)

            val aboKey = findPreference<EditTextPreference>("abo_key")
            aboKey?.setOnPreferenceChangeListener { _: Preference, _: Any ->
                PreferenceManager.getDefaultSharedPreferences(context).edit().putLong("last_refresh", 0).apply()
                true
            }

            findPreference<Preference>("show_heise_plus")?.setOnPreferenceChangeListener { _: Preference, _: Any ->
                PreferenceManager.getDefaultSharedPreferences(context).edit().putLong("last_refresh", 0).apply()
                true
            }
        }

        override fun onPreferenceTreeClick(preference: Preference?): Boolean {
            if (preference != null) {
                when (preference.key) {
                    "choose_layout" -> {
                        val intent = Intent(context, ArticleView::class.java)
                        intent.setData(Uri.parse("https://www.golem.de/sonstiges/ansicht/"))
                        intent.putExtra(FORCE_WEBVIEW, true)
                        intent.putExtra(NO_ARTICLE, true)
                        startActivity(intent)
                        return true
                    }

                    "how_to_key" -> {
                        val intent = Intent(context, ArticleView::class.java)
                        intent.setData(Uri.parse("https://account.golem.de/product/subscription"))
                        intent.putExtra(FORCE_WEBVIEW, true)
                        intent.putExtra(NO_ARTICLE, true)
                        startActivity(intent)
                        return true
                    }

                    "how_to_darkmode" -> {
                        val intent = Intent(context, ArticleView::class.java)
                        intent.setData(Uri.parse("https://account.golem.de/product/subscription#videotype1"))
                        intent.putExtra(FORCE_WEBVIEW, true)
                        intent.putExtra(NO_ARTICLE, true)
                        startActivity(intent)
                        return true
                    }

                    "github" -> {
                        val intent = Intent(Intent.ACTION_VIEW)
                        intent.data = Uri.parse("https://github.com/sengst/android-reader")
                        startActivity(intent)
                        return true
                    }

                    "start_contact" -> {
                        val intent = Intent(Intent.ACTION_VIEW)
                        intent.data = Uri.parse("https://github.com/sengst/android-reader/issues")
                        startActivity(intent)
                        return true
                    }

                    "licenses" -> {
                        val intent = Intent(Intent.ACTION_VIEW)
                        intent.data = Uri.parse("https://github.com/sengst/android-reader/blob/master/THIRD_PARTY_NOTICES.md")
                        startActivity(intent)
                        return true
                    }

                    "open_source_license" -> {
                        val intent = Intent(Intent.ACTION_VIEW)
                        intent.data = Uri.parse("https://github.com/sengst/android-reader/blob/master/LICENSE.md")
                        startActivity(intent)
                        return true
                    }

                    "join_beta" -> {
                        val intent = Intent(Intent.ACTION_VIEW)
                        intent.data = Uri.parse("https://play.google.com/apps/testing/com.sengst.techradar")
                        startActivity(intent)
                        return true
                    }

                    "privacy" -> {
                        val intent = Intent(context, ArticleView::class.java)
                        intent.setData(Uri.parse("https://projekte.eknoes.de/datenschutz.html"))
                        intent.putExtra(FORCE_WEBVIEW, true)
                        intent.putExtra(NO_ARTICLE, true)
                        startActivity(intent)
                        return true
                    }

                    "open_imprint" -> {
                        val intent = Intent(context, ArticleView::class.java)
                        intent.setData(Uri.parse("https://www.golem.de/sonstiges/impressum.html"))
                        startActivity(intent)
                        return true
                    }
                }

            }

            return super.onPreferenceTreeClick(preference)
        }

    }
}