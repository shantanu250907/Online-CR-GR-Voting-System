package com.example.prac1.api;

import com.example.prac1.model.Candidate;
import com.example.prac1.model.Election;
import com.example.prac1.model.LoginRequest;
import com.example.prac1.model.Student;
import com.example.prac1.model.Vote;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    // Student APIs
    @POST("api/students/login")
    Call<Student> loginStudent(@Body LoginRequest loginRequest);

    @POST("api/students/register")
    Call<Student> registerStudent(@Body Student student);

    @GET("api/students")
    Call<List<Student>> getAllStudents();

    @DELETE("api/students/{id}")
    Call<Void> deleteStudent(@Path("id") String id);

    @PUT("api/students/{id}/eligibility")
    Call<String> updateStudentEligibility(@Path("id") String id, @Query("eligible") boolean eligible);

    // Candidate APIs
    @GET("api/candidates")
    Call<List<Candidate>> getAllCandidates();

    @POST("api/candidates")
    Call<Candidate> addCandidate(@Body Candidate candidate);

    @PUT("api/candidates/{id}")
    Call<Candidate> updateCandidate(@Path("id") String id, @Body Candidate candidate);

    @DELETE("api/candidates/{id}")
    Call<Void> deleteCandidate(@Path("id") String id);

    // Election APIs
    @GET("api/elections")
    Call<List<Election>> getAllElections();

    @GET("api/elections/active")
    Call<List<Election>> getActiveElections();

    @POST("api/elections")
    Call<Election> createElection(@Body Election election);

    @PUT("api/elections/{id}/toggle-status")
    Call<Election> toggleElectionStatus(@Path("id") String id);

    @DELETE("api/elections/{id}")
    Call<Void> deleteElection(@Path("id") String id);

    // Voting APIs
    @GET("api/candidates/{electionId}")
    Call<List<Candidate>> getCandidates(@Path("electionId") String electionId);

    @POST("api/vote")
    Call<String> castVote(@Body Vote vote);

    @GET("api/votes/count")
    Call<Long> getTotalVotesCount();

    @GET("api/results/{electionId}")
    Call<List<com.example.prac1.model.CandidateResult>> getResults(@Path("electionId") String electionId);

    @GET("api/vote/check")
    Call<Boolean> checkVoteStatus(@Query("studentId") String studentId, @Query("electionId") String electionId);
}
