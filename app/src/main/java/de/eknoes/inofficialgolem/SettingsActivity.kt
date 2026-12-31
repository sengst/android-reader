package de.eknoes.inofficialgolem

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.preference.EditTextPreference
import androidx.preference.MultiSelectListPreference
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.PreferenceScreen
import com.google.android.material.appbar.MaterialToolbar
import de.eknoes.inofficialgolem.ArticleFragment.FORCE_WEBVIEW
import de.eknoes.inofficialgolem.ArticleFragment.NO_ARTICLE

class SettingsActivity : AppCompatActivity(),
    PreferenceFragmentCompat.OnPreferenceStartScreenCallback {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.settings_activity)
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.settings, SettingsFragment())
                .commit()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        if (supportFragmentManager.backStackEntryCount > 0) {
            supportFragmentManager.popBackStack()
        } else {
            finish()
        }
        return true
    }

    override fun onPreferenceStartScreen(
        caller: PreferenceFragmentCompat,
        pref: PreferenceScreen
    ): Boolean {
        val fragment = SettingsFragment().apply {
            arguments = Bundle().apply {
                putString(PreferenceFragmentCompat.ARG_PREFERENCE_ROOT, pref.key)
            }
        }
        supportFragmentManager.beginTransaction()
            .replace(R.id.settings, fragment)
            .addToBackStack(pref.key)
            .commit()
        return true
    }

    class SettingsFragment : PreferenceFragmentCompat() {
        override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
            setPreferencesFromResource(R.xml.preferences, rootKey)
            if (rootKey == null) {
                updateCardColorPreferences()
            }

            findPreference<EditTextPreference>("abo_key")?.setOnPreferenceChangeListener { _, _ ->
                SourcePreferences.resetRefreshTimes(requireContext())
                true
            }
            findPreference<Preference>("hide_ads")?.setOnPreferenceChangeListener { _, _ ->
                SourcePreferences.resetRefreshTimes(requireContext())
                true
            }
            listOf("show_golem_plus", "show_heise_plus", "show_t3n_plus").forEach { key ->
                findPreference<Preference>(key)?.setOnPreferenceChangeListener { _, _ ->
                    SourcePreferences.resetRefreshTimes(requireContext())
                    true
                }
            }

            findPreference<MultiSelectListPreference>(SourcePreferences.ENABLED_SOURCES)
                ?.setOnPreferenceChangeListener { _, newValue ->
                    val selected = (newValue as? Set<*>)?.mapNotNull { it as? String }?.toSet().orEmpty()
                    val hasKnownSource = NewsSource.values().any { selected.contains(it.id) }
                    if (!hasKnownSource) {
                        Toast.makeText(context, R.string.source_selection_empty, Toast.LENGTH_SHORT).show()
                        false
                    } else {
                        SourcePreferences.resetRefreshTimes(requireContext())
                        true
                    }
                }
        }

        private fun updateCardColorPreferences() {
            updateCardColorPreference(
                SourcePreferences.CARD_BACKGROUND_COLOR,
                SourcePreferences.getCardBackgroundColor(requireContext()),
                SourcePreferences.hasCustomCardBackgroundColor(requireContext())
            )
            updateCardColorPreference(
                SourcePreferences.CARD_TEXT_COLOR,
                SourcePreferences.getCardTextColor(requireContext()),
                SourcePreferences.hasCustomCardTextColor(requireContext())
            )
        }

        private fun updateCardColorPreference(key: String, color: Int, custom: Boolean) {
            val preference = findPreference<Preference>(key) ?: return
            preference.icon = ColorPickerView.createSwatchDrawable(requireContext(), color)
            preference.summary = getString(if (custom) R.string.color_custom else R.string.source_color_default)
        }

        private fun showCardColorPicker(background: Boolean) {
            val title = getString(
                if (background) R.string.card_background_color_title
                else R.string.card_text_color_title
            )
            val initialColor = if (background) {
                SourcePreferences.getCardBackgroundColor(requireContext())
            } else {
                SourcePreferences.getCardTextColor(requireContext())
            }
            ColorPickerDialog(
                requireContext(),
                title,
                initialColor,
                getString(R.string.source_color_default),
                Runnable {
                    if (background) {
                        SourcePreferences.resetCardBackgroundColor(requireContext())
                    } else {
                        SourcePreferences.resetCardTextColor(requireContext())
                    }
                    updateCardColorPreferences()
                },
                ColorPickerDialog.OnColorSelectedListener { color ->
                    if (background) {
                        SourcePreferences.saveCardBackgroundColor(requireContext(), color)
                    } else {
                        SourcePreferences.saveCardTextColor(requireContext(), color)
                    }
                    updateCardColorPreferences()
                }
            ).show()
        }

        override fun onPreferenceTreeClick(preference: Preference?): Boolean {
            if (preference != null) {
                when (preference.key) {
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

                    "privacy" -> {
                        val intent = Intent(context, ArticleView::class.java)
                        intent.setData(Uri.parse("file:///android_asset/privacy.html"))
                        intent.putExtra(FORCE_WEBVIEW, true)
                        intent.putExtra(NO_ARTICLE, true)
                        startActivity(intent)
                        return true
                    }

                    "card_background_color" -> {
                        showCardColorPicker(true)
                        return true
                    }

                    "card_text_color" -> {
                        showCardColorPicker(false)
                        return true
                    }

                    "source_order" -> {
                        val intent = Intent(context, SourceOrderActivity::class.java)
                        startActivity(intent)
                        return true
                    }

                    "source_colors" -> {
                        val intent = Intent(context, SourceColorsActivity::class.java)
                        startActivity(intent)
                        return true
                    }

                    "open_imprint" -> {
                        val intent = Intent(context, ImprintsActivity::class.java)
                        startActivity(intent)
                        return true
                    }
                }
            }
            return super.onPreferenceTreeClick(preference)
        }
    }
}
