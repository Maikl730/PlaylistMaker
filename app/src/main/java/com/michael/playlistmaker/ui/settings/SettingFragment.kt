package com.michael.playlistmaker.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.Switch
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.Fragment
import com.michael.playlistmaker.R
import com.michael.playlistmaker.domain.settings.api.ThemeSwitcherControlInteractor
import com.michael.playlistmaker.presentation.settings.SettingsViewModel
import com.michael.playlistmaker.util.YsDisplayMedium
import com.michael.playlistmaker.util.YsDisplayRegular
//import com.michael.playlistmaker.util.YsDisplayMedium
//import com.michael.playlistmaker.util.YsDisplayRegular
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.java.KoinJavaComponent.getKoin



class SettingFragment: Fragment()
{
    private val viewModel by viewModel<SettingsViewModel>()
    private val themeSwitcherControlInteractor: ThemeSwitcherControlInteractor = getKoin().get()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return ComposeView(requireContext()).apply {
            setContent {
                SettingsScreen(
                    themeSwitcherControlInteractor.getPosition(),
                    {checked -> themeSwitcherControlInteractor.switchTheme(checked)},
                    {viewModel?.share()},
                    {viewModel?.support()},
                    {viewModel?.declaration()},
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }

    @Composable
    @Preview(name = "portrait", showSystemUi = true)
    private fun preveiw() {

        SettingsScreen(
            false,
            {},
            {},
            {},
            {},
            modifier = Modifier.fillMaxSize()
        )
    }



    @Composable
    fun SettingsScreen(
        darkThemeEnabled: Boolean,
        onDarkThemeChange: (Boolean) -> Unit,
        onShareClick: () -> Unit,
        onSupportClick: () -> Unit,
        onAgreementClick: () -> Unit,
        modifier: Modifier = Modifier,
    ) {

        var textColor = colorResource(R.color.YPblack)
        var backColor = colorResource(R.color.white)
        if (darkThemeEnabled == true){
            textColor = colorResource(R.color.white)
            backColor = colorResource(R.color.YPblack)
        }

        Box (
            modifier = modifier
                .fillMaxSize()
                .background(backColor)
        ){
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(start = 16.dp, end = 12.dp)
                    .background(backColor)
            ) {
                Text(
                    text = stringResource(R.string.settings),
                    fontSize = 22.sp,
                    fontFamily = YsDisplayMedium,
                    // fontWeight = FontWeight.SemiBold,
                    color = textColor,
                    modifier = Modifier.padding(
                        top = 14.dp,
                        bottom = 40.dp,
                    )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(61.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.dark_theme),
                        modifier = Modifier.weight(1f),
                        fontFamily = YsDisplayRegular,
                        fontSize = 16.sp,
                        //fontWeight = FontWeight.Normal,
                        color = textColor
                    )

                    Switch(
                        checked = darkThemeEnabled,
                        onCheckedChange = { onDarkThemeChange(it) }
                    )
                }

                SettingsRow(
                    title = stringResource(R.string.share),
                    onClick = onShareClick,
                    R.drawable.share,
                    darkThemeEnabled
                )

                SettingsRow(
                    title = stringResource(R.string.write_support),
                    onClick = onSupportClick,
                    R.drawable.support,
                    darkThemeEnabled
                )

                SettingsRow(
                    title = stringResource(R.string.user_declaration),
                    onClick = onAgreementClick,
                    R.drawable.arrow_forward,
                    darkThemeEnabled
                )
            }
        }

    }


    @Composable
    private fun SettingsRow(
        title: String,
        onClick: () -> Unit,
        @DrawableRes trailingRes: Int? = null,
        darkThemeEnabled: Boolean
    ) {
        var textColor = colorResource(R.color.YPblack)
        if (darkThemeEnabled == true){
            textColor = colorResource(R.color.white)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(61.dp)
                .clickable(onClick = onClick),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                modifier = Modifier.weight(1f),
                fontFamily = YsDisplayRegular,
                fontSize = 16.sp,
                //fontWeight = FontWeight.Normal,
                color = textColor
            )

            if (trailingRes != null) {
                Image(
                    painter = painterResource(trailingRes),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(start = 12.dp)
                        .size(24.dp)
                )
            }
        }
    }



    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel?.observeDoIntent()?.observe(viewLifecycleOwner) {
            startActivity(it!!)
        }


            /*

        binding.switchTheme.isChecked =  themeSwitcherControlInteractor.getPosition()
        binding.switchTheme.setOnCheckedChangeListener { switcher, checked ->
            themeSwitcherControlInteractor.switchTheme(checked)
        }

             */
    }
}