package com.vipgaming.booster;

interface IShellService {
    String runCommand(String command) = 1;
    void destroy() = 16777114;
}
