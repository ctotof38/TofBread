package com.totof.bread

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.BundleCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.totof.bread.data.Input
import com.totof.bread.databinding.FragmentInputBinding
import com.totof.bread.process.InputInterface
import com.totof.bread.viewmodel.BreadViewModel

class InputFragment : Fragment(), InputInterface {
    private var _binding: FragmentInputBinding? = null
    private val binding get() = _binding!!
    private val viewModel: BreadViewModel by activityViewModels()
    private lateinit var input: Input

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        input = (arguments?.let { BundleCompat.getSerializable(it, ARG_INPUT, Input::class.java) }) ?: viewModel.input.value!!
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentInputBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.nbPainsSimple.setText(input.nbPainSimple.toString())
        binding.nbPainsGraine.setText(input.nbPainGraine.toString())
        binding.nbDemiPainsSimple.setText(input.nbDemiPainSimple.toString())
        binding.nbDemiPainsGraine.setText(input.nbDemiPainGraine.toString())
        binding.nbPainsSimpleMoule.setText(input.nbPainSimpleMoule.toString())
        binding.nbPainsGraineMoule.setText(input.nbPainGraineMoule.toString())
        binding.nbDemiPainsSimpleMoule.setText(input.nbDemiPainSimpleMoule.toString())
        binding.nbDemiPainsGraineMoule.setText(input.nbDemiPainGraineMoule.toString())
        binding.levainActuel.setText(input.levainActuel.toString())

        val rowHeightDp = 75 // 95dp décale exactement de 2 lignes complètes pour afficher 5 valeurs
        val offsetPx = (rowHeightDp * resources.displayMetrics.density).toInt()

        var currentFocusedView: View? = null
        val editTexts = listOf(
            binding.nbPainsSimple, binding.nbPainsGraine,
            binding.nbDemiPainsSimple, binding.nbDemiPainsGraine,
            binding.nbPainsSimpleMoule, binding.nbPainsGraineMoule,
            binding.nbDemiPainsSimpleMoule, binding.nbDemiPainsGraineMoule,
            binding.levainActuel
        )
        for (et in editTexts) {
            et.setOnFocusChangeListener { v, hasFocus ->
                if (hasFocus) {
                    currentFocusedView = v
                    v.post {
                        val targetY = maxOf(0, v.top - offsetPx)
                        binding.scrollView.smoothScrollTo(0, targetY)
                    }
                } else {
                    if (currentFocusedView == v) {
                        currentFocusedView = null
                    }
                }
            }
        }

        var wasImeVisible = false
        ViewCompat.setOnApplyWindowInsetsListener(binding.scrollView) { v, insets ->
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val bottomPadding = ime.bottom + bars.bottom
            v.setPadding(v.paddingLeft, v.paddingTop, v.paddingRight, bottomPadding)

            val isImeVisible = insets.isVisible(WindowInsetsCompat.Type.ime())
            if (isImeVisible) {
                currentFocusedView?.let { focused ->
                    focused.post {
                        val targetY = maxOf(0, focused.top - offsetPx)
                        binding.scrollView.smoothScrollTo(0, targetY)
                    }
                }
            }

            if (wasImeVisible && !isImeVisible) {
                currentFocusedView = null
                binding.scrollView.smoothScrollTo(0, 0)
            }
            wasImeVisible = isImeVisible
            insets
        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context !is MainFragmentCallBack) {
            throw RuntimeException("$context must implement MainFragmentCallBack")
        }
    }

    override fun update() {
        _binding?.let {
            input.setNbPainSimple(it.nbPainsSimple.text.toString(), input.nbPainSimple)
            input.setNbPainGraine(it.nbPainsGraine.text.toString(), input.nbPainGraine)
            input.setNbDemiPainSimple(it.nbDemiPainsSimple.text.toString(), input.nbDemiPainSimple)
            input.setNbDemiPainGraine(it.nbDemiPainsGraine.text.toString(), input.nbDemiPainGraine)
            input.setNbPainSimpleMoule(it.nbPainsSimpleMoule.text.toString(), input.nbPainSimpleMoule)
            input.setNbPainGraineMoule(it.nbPainsGraineMoule.text.toString(), input.nbPainGraineMoule)
            input.setNbDemiPainSimpleMoule(it.nbDemiPainsSimpleMoule.text.toString(), input.nbDemiPainSimpleMoule)
            input.setNbDemiPainGraineMoule(it.nbDemiPainsGraineMoule.text.toString(), input.nbDemiPainGraineMoule)
            input.setLevainActuel(it.levainActuel.text.toString(), input.levainActuel)
            viewModel.notifyDataChanged()
        }
    }

    companion object {
        private const val ARG_INPUT = "input"
        fun newInstance(input: Input?): InputFragment {
            val fragment = InputFragment()
            val args = Bundle()
            args.putSerializable(ARG_INPUT, input)
            fragment.arguments = args
            return fragment
        }
    }
}
