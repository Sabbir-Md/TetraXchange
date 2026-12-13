
package com.tetraxchange.admin.service;

import com.tetraxchange.common.Result;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DownstreamResponseService {

    public <T> T requireSuccess(
            Result<T> response,
            String serviceName
    ) {

        if (response == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    serviceName + " returned an empty response"
            );
        }

        if (response.getCode() != 200) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    serviceName + " could not complete the operation"
            );
        }

        if (response.getData() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    serviceName + " returned no data"
            );
        }

        return response.getData();
    }
}
