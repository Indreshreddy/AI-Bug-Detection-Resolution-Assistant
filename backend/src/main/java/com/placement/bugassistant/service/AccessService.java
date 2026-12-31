package com.placement.bugassistant.service;
import com.placement.bugassistant.model.*;
import com.placement.bugassistant.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
@Service
public class AccessService {
 private final ProjectMemberRepository members; private final CurrentUser current;
 public AccessService(ProjectMemberRepository m,CurrentUser c){members=m;current=c;}
 public void requireProject(Long id){var u=current.get();if(!members.existsByProjectIdAndUserId(id,u.getId()) && !isOwner(id,u.getId()))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"You are not a member of this project");}
 private boolean isOwner(Long projectId,Long userId){return members.findByProjectIdAndUserId(projectId,userId).isPresent();}
}
