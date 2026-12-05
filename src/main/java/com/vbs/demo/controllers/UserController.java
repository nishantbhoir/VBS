package com.vbs.demo.controllers;

import com.vbs.demo.dto.DisplayDto;
import com.vbs.demo.dto.LoginDto;
import com.vbs.demo.dto.UpdateProfileDto;
import com.vbs.demo.models.History;
import com.vbs.demo.models.Transactions;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.HistoryRepo;
import com.vbs.demo.repositories.TransactionRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class UserController
{
    @Autowired
    UserRepo userRepo;
    @Autowired
    HistoryRepo historyRepo;
    @Autowired
    TransactionRepo transactionRepo;
    @PostMapping("/register")
    public String register(@RequestBody User user)
    {
        userRepo.save(user);
        return "REGISTRATION SUCCESSFULLY";
    }
    @PostMapping("/login")
    public String login(@RequestBody LoginDto u) {
        User user = userRepo.findByUsername(u.getUsername());
        if (user == null) {
            return "User not found";
        }
        if (!u.getPassword().equals(user.getPassword()))
        {
            return "Password Incorrect";
        }
        if(!u.getRole().equals(user.getRole()))
        {
            return "Role Incorrect";
        }
        return String.valueOf(user.getId());
    }
    @GetMapping("/get-details/{id}") //GetMapping does takes request of variable id from frontend and matches /get-details with URL
    public DisplayDto display(@PathVariable int  id) //DisplayDto is return type because of two return variable types PathVariable for taking variable id from "/get-details/{id}"
    {
        User user = userRepo.findById(id).orElseThrow(()->new RuntimeException("USER NOT FOUND")); //userRepo.findBy for finding the rows with respect to variable entered .orElseThrow(()->new RuntimeException("USER NOT FOUND")) is for if id not found
        DisplayDto displayDto = new DisplayDto();
        displayDto.setUsername(user.getUsername()); //displayDto.Username = user.Username
        displayDto.setBalance((user.getBalance())); //displayDto.Balance = user.Balance
        return displayDto; //return type should be object
    }
    @PostMapping("/update")
    public String updateprofile(@RequestBody UpdateProfileDto updateProfileDto)
    {
        User user = userRepo.findById(updateProfileDto.getId()).orElseThrow(()->new RuntimeException("USER NOT FOUND"));
        if(updateProfileDto.getKey().equalsIgnoreCase("name"))
        {
            if(user.getName().equals(updateProfileDto.getValue())) return "NAME CANNOT BE SAME";
            user.setName(updateProfileDto.getValue());
        }
        else if (updateProfileDto.getKey().equalsIgnoreCase("password"))
        {
            if(user.getPassword().equals(updateProfileDto.getValue())) return "PASSWORD CANNOT BE SAME";
            user.setPassword(updateProfileDto.getValue());
        }
        else if (updateProfileDto.getKey().equalsIgnoreCase("email"))
        {
            if(user.getEmail().equals(updateProfileDto.getValue())) return "GMAIL CANNOT BE SAME";
            User user1 = userRepo.findByEmail(updateProfileDto.getValue());
            if (user1!=null) return "EMAIL ALREADY EXITS";
            user.setEmail(updateProfileDto.getValue());
        }
        else
        {
            return "INVALID REQUEST";
        }
        userRepo.save(user);
        return "PROFILE UPDATE SUCCESSFULLY";
    }
    @PostMapping("/add/{adminId}")
    public String adduser(@RequestBody User user,@PathVariable int adminId)
    {
        History history = new History();
        history.setDescription("ADMIN "+adminId+" CREATED USER "+user.getUsername());
        userRepo.save(user);
        Transactions transactions = new Transactions();
        transactions.setAmount(user.getBalance());
        transactions.setCurrBalance(user.getBalance());
        transactions.setDescription("Rs "+user.getBalance()+" DEPOSITED SUCCESSFULLY");
        transactions.setUserId(user.getId());
        transactionRepo.save(transactions);
        historyRepo.save(history);
        return "USER ADDED SUCCESSFULLY";
    }
    @GetMapping("/users")
    public List<User> getAllUsers(@RequestParam String sortBy,@RequestParam String order)
    {
        Sort sort;
        if(order.equalsIgnoreCase("desc"))
        {
            sort= Sort.by(sortBy).descending();
        }
        else
        {
            sort= Sort.by(sortBy).ascending();
        }
        return userRepo.findAllByRole("customer",sort);
    }
    @GetMapping("/users/{keyword}")
    public List<User> search(@PathVariable String keyword)
    {
        return userRepo.findAllByUsernameContainingIgnoreCaseAndRole(keyword,"customer");
    }
    @DeleteMapping("/delete-user/{userId}/admin/{adminId}")
    public String deleteuser(@PathVariable int userId,@PathVariable int adminId)
    {
        User user = userRepo.findById(userId).orElseThrow(()->new RuntimeException("USER NOT FOUND"));
        if(user.getBalance()>0) return "BALANCE CANNOT BE GREATER THAN ZERO";
        History history = new History();
        history.setDescription("ADMIN "+adminId+" DELETED USER "+user.getUsername());
        historyRepo.save(history);
        userRepo.delete(user);
        return "USER DELETED SUCCESSFULLY";
    }
    @GetMapping("/histories")
    public List<History> giveHistory()
    {
        return historyRepo.findAll();
    }
}
