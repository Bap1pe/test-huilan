package com.example.cruddemo3.service.impl;

import com.example.cruddemo3.entity.Tag;
import com.example.cruddemo3.mapper.TagMapper;
import com.example.cruddemo3.service.TagService;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TagServiceImpl implements TagService {

    @Autowired
    private TagMapper tagMapper;

    @Override
    public List<Tag> listAll() {
        return tagMapper.findAll();
    }
}
