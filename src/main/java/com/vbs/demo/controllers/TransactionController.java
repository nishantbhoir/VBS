package com.vbs.demo.controllers;

import com.vbs.demo.dto.TransactionDto;
import com.vbs.demo.dto.TransferDto;
import com.vbs.demo.models.Transactions;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.TransactionRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class TransactionController
{
    @Autowired
    UserRepo userRepo;
    @Autowired
    TransactionRepo transactionRepo;
    @PostMapping("/deposit")
    public String deposit(@RequestBody TransactionDto transactionDto)
    {
        User user = userRepo.findById(transactionDto.getId()).orElseThrow(()->new RuntimeException("USER NOT FOUND"));
        double newBalance = user.getBalance()+transactionDto.getAmount();
        user.setBalance(newBalance);
        userRepo.save(user);

        Transactions transactions = new Transactions();
        transactions.setAmount(transactionDto.getAmount());
        transactions.setCurrBalance(newBalance);
        transactions.setDescription("Rs "+transactionDto.getAmount()+" DEPOSITED SUCCESSFULLY");
        transactions.setUserId(transactionDto.getId());
        transactionRepo.save(transactions);
        return "AMOUNT DEPOSITED SUCCESSFULLY";
    }
    @PostMapping("/withdraw")
    public String withdraw(@RequestBody TransactionDto transactionDto)
    {
        User user = userRepo.findById(transactionDto.getId()).orElseThrow(()->new RuntimeException("USER NOT FOUND"));
        double newBalance = user.getBalance()-transactionDto.getAmount();
        if (newBalance<0)
        {
            return "INSUFFICIENT BALANCE";
        }
        user.setBalance(newBalance);
        userRepo.save(user);
        Transactions transactions = new Transactions();
        transactions.setAmount(transactionDto.getAmount());
        transactions.setCurrBalance(newBalance);
        transactions.setDescription("Rs "+transactionDto.getAmount()+" WITHDRAWAL SUCCESSFULLY");
        transactions.setUserId(transactionDto.getId());
        transactionRepo.save(transactions);
        return "AMOUNT WITHDRAWAL SUCCESSFULLY";
    }
    @PostMapping("/transfer")
    public String transfer(@RequestBody TransferDto transferDto)
    {
        User sender = userRepo.findById(transferDto.getId()).orElseThrow(()-> new RuntimeException("INVALID USERNAME"));
        User receiver = userRepo.findByUsername(transferDto.getUsername());
        if(receiver == null) return "INVALID USERNAME";
        if(transferDto.getAmount()<1) return "INSUFFICIENT BALANCE";
        if(sender.getId()== receiver.getId()) return "CANNOT SELF TRANSFER";
        double sbalance = sender.getBalance()- transferDto.getAmount();
        if(sbalance<0) return "INVALID TRANSFER";
        sender.setBalance(sbalance);
        receiver.setBalance(receiver.getBalance()+transferDto.getAmount());
        userRepo.save(sender);
        userRepo.save(receiver);

        Transactions t1 = new Transactions();
        Transactions t2 = new Transactions();

        t1.setAmount(transferDto.getAmount());
        t1.setDescription("Rs "+transferDto.getAmount()+" SENT TO "+transferDto.getUsername());
        t1.setCurrBalance(sbalance);
        t1.setUserId(sender.getId());

        t2.setDescription("Rs "+transferDto.getAmount()+" RECEIVED FROM "+sender.getUsername());
        t2.setUserId(receiver.getId());
        t2.setCurrBalance(receiver.getBalance());
        t2.setAmount(transferDto.getAmount());

        transactionRepo.save(t1);
        transactionRepo.save(t2);

        return "TRANSFER SUCCESSFULLY";
    }
    @GetMapping("/passbook/{id}")
    public List<Transactions> getPassbook(@PathVariable int id)
    {
        return transactionRepo.findAllByUserId(id);
    }
}
