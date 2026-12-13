package com.vipgaming.booster;

interface IShellService {
    String runCommand(String command);
    void destroy() = 16777114;
}
