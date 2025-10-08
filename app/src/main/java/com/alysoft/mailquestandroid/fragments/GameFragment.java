package com.alysoft.mailquestandroid.fragments;

import android.os.Bundle;
import android.util.Log;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.alysoft.dankengine.Main;
import com.alysoft.dankengine.backends.android.AndroidBackend;
import com.alysoft.mailquestandroid.R;
import com.alysoft.mailquestandroid.databinding.FragmentGameBinding;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link GameFragment#newInstance} factory method to
 * create an instance of this fragment.
 *
 */
public class GameFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public GameFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment GameFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static GameFragment newInstance(String param1, String param2) {
        GameFragment fragment = new GameFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    private FragmentGameBinding binding;
    // background threads are very important for this job
    private ExecutorService threading = Executors.newSingleThreadExecutor();

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        this.binding = FragmentGameBinding.inflate(inflater, container, false);
        // return root view
        return this.binding.getRoot();
    }

    @Override
    public void onStart() {
        super.onStart();
        Log.d("GameFragment", "onStart called");
        // run the main thread
        this.threading.execute(new runDankEngineGame());
    }

    class runDankEngineGame implements Runnable{

        @Override
        public void run() {
            // TODO: be able to set these by the user at runtime
            String[] the_args = new String[]{"-debug"};
            // create new android backend
            AndroidBackend android = new AndroidBackend(the_args, getActivity(), getContext(), binding.gameView, "MailQuestAndroid", binding);
            // execute the main loop
            Main.main(the_args, android);
        }
    }
}