package com.example.prac1.api;

import com.example.prac1.model.Candidate;
import com.example.prac1.model.Student;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface VotingApiService {
    @retrofit2.http.Headers("Content-Type: text/plain")
    @POST("login/student")
    Call<Student> loginStudent(@Body String studentId);

    @GET("candidates/{electionId}")
    Call<List<Candidate>> getCandidates(@Path("electionId") String electionId);

    @POST("vote")
    Call<String> castVote(@Body com.example.prac1.api.VoteRequest voteRequest);

    @POST("admin/students")
    Call<Student> addStudent(@Body Student student);

    @GET("admin/students")
    Call<List<Student>> getAllStudents();

    @POST("admin/candidates")
    Call<Candidate> addCandidate(@Body Candidate candidate);

    @GET("results/{electionId}")
    Call<List<com.example.prac1.model.CandidateResult>> getResults(@Path("electionId") String electionId);
}
