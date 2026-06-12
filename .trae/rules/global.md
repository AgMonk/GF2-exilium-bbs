---
alwaysApply: true
---

# 网络请求

除非特别说明，网络请求都应当放入ViewModel中，在viewModelScope中执行
除非特别说明，viewModel中的网络请求都应当管理自己独立的loading状态
除非特别说明，viewModel中网络请求获得的数据都应当放入viewModel中
